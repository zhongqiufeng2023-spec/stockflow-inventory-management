package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.TenantReq;
import com.elec5619.stockflow.dto.TenantResp;
import com.elec5619.stockflow.entity.Access;
import com.elec5619.stockflow.entity.Tenant;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.entity.type.Role;
import com.elec5619.stockflow.error.*;
import com.elec5619.stockflow.repository.AccessRepository;
import com.elec5619.stockflow.repository.TenantRepository;
import com.elec5619.stockflow.repository.UserRepository;
import com.elec5619.stockflow.tool.SchemaManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TenantServiceImplTest {

    @Mock
    private TenantRepository tenantRepo;

    @Mock
    private AccessRepository accessRepo;

    @Mock
    private UserRepository userRepo;

    @Mock
    private SchemaManager schemaManager;

    @Mock
    private List<Class<?>> tenantEntities;

    @InjectMocks
    private TenantServiceImpl tenantService;

    private Tenant tenant;
    private User owner;
    private Long tenantId;
    private Long userId;

    @BeforeEach
    void initSync() {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.initSynchronization();
        }
    }

    @AfterEach
    void clearSync() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @BeforeEach
    void setUp() {
        tenantId = 1L;
        userId = 100L;

        owner = new User();
        owner.setId(userId);
        owner.setName("Owner");
        owner.setEmail("owner@example.com");

        tenant = new Tenant();
        tenant.setId(tenantId);
        tenant.setName("Test Tenant");
        tenant.setDescription("Test Description");
    }

    @Test
    void get_ShouldReturnTenant_WhenTenantExists() {
        // Arrange
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act
        TenantResp result = tenantService.get(tenantId);

        // Assert
        assertNotNull(result);
        assertEquals(tenantId, result.id());
        assertEquals("Test Tenant", result.name());
        assertEquals("Test Description", result.description());
        verify(tenantRepo).findById(tenantId);
    }

    @Test
    void get_ShouldThrowException_WhenTenantNotFound() {
        // Arrange
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.empty());

        // Act & Assert
        TenantNotFoundException exception = assertThrows(TenantNotFoundException.class,
                () -> tenantService.get(tenantId));
        assertTrue(exception.getMessage().contains(tenantId.toString()));
        verify(tenantRepo).findById(tenantId);
    }

    @Test
    void update_ShouldUpdateTenant_WhenTenantExists() {
        // Arrange
        TenantReq req = new TenantReq("Updated Tenant", "Updated Description");
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act
        TenantResp result = tenantService.update(tenantId, req);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Tenant", result.name());
        assertEquals("Updated Description", result.description());
        // Note: update method doesn't explicitly call save, JPA will persist in transaction
        assertEquals("Updated Tenant", tenant.getName()); // Verify object was modified
    }

    @Test
    void update_ShouldThrowException_WhenTenantNotFound() {
        // Arrange
        TenantReq req = new TenantReq("Updated Tenant", "Updated Description");
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.empty());

        // Act & Assert
        TenantNotFoundException exception = assertThrows(TenantNotFoundException.class,
                () -> tenantService.update(tenantId, req));
        assertTrue(exception.getMessage().contains(tenantId.toString()));
        verify(tenantRepo, never()).save(any(Tenant.class));
    }

    @Test
    void update_ShouldPreserveExistingValues_WhenFieldsAreNull() {
        // Arrange
        TenantReq req = new TenantReq(null, null);
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));
        when(tenantRepo.save(any(Tenant.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        TenantResp result = tenantService.update(tenantId, req);

        // Assert
        assertNotNull(result);
        assertEquals("Test Tenant", result.name());
        assertEquals("Test Description", result.description());
    }

    @Test
    void update_ShouldThrowException_WhenNameIsEmpty() {
        // Arrange
        TenantReq req = new TenantReq("   ", "Description");
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act & Assert
        TenantNameRequiredException exception = assertThrows(TenantNameRequiredException.class,
                () -> tenantService.update(tenantId, req));
        assertNotNull(exception);
    }

    @Test
    void update_ShouldThrowException_WhenNameIsTooLong_Variant() {
        // Arrange
        String longName = "a".repeat(121); // Exceeds 120 character limit
        TenantReq req = new TenantReq(longName, "Description");
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act & Assert
        TenantNameTooLongException exception = assertThrows(TenantNameTooLongException.class,
                () -> tenantService.update(tenantId, req));
        assertTrue(exception.getMessage().contains("120"));
    }

    @Test
    void update_ShouldThrowException_WhenDescriptionIsTooLong_Variant() {
        // Arrange
        String longDescription = "a".repeat(4001); // Exceeds 4000 character limit
        TenantReq req = new TenantReq("Test Tenant", longDescription);
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act & Assert
        TenantDescriptionTooLongException exception = assertThrows(TenantDescriptionTooLongException.class,
                () -> tenantService.update(tenantId, req));
        assertTrue(exception.getMessage().contains("4000"));
    }

    @Test
    void createOne_ShouldCreateTenantAndAccess_WhenValid() {
        // Arrange
        TenantReq req = new TenantReq("New Tenant", "New Description");
        when(userRepo.findById(userId)).thenReturn(Optional.of(owner));
        when(tenantRepo.save(any(Tenant.class))).thenAnswer(invocation -> {
            Tenant t = invocation.getArgument(0);
            t.setId(tenantId);
            return t;
        });
        when(accessRepo.save(any(Access.class))).thenAnswer(invocation -> invocation.getArgument(0));
        // Schema manager will be called after commit, so we can't easily verify it in unit tests

        // Act
        TenantResp result = tenantService.createOne(userId, req);

        // Assert
        assertNotNull(result);
        assertEquals(tenantId, result.id());
        assertEquals("New Tenant", result.name());
        verify(tenantRepo).save(any(Tenant.class));
        verify(accessRepo).save(argThat(a -> a.getRole() == Role.OWNER));
    }

    @Test
    void createOne_ShouldThrowException_WhenUserNotFound() {
        // Arrange
        TenantReq req = new TenantReq("New Tenant", "New Description");
        when(userRepo.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> tenantService.createOne(userId, req));
        assertTrue(exception.getMessage().contains(userId.toString()));
        verify(tenantRepo, never()).save(any(Tenant.class));
    }

    @Test
    void createOne_ShouldThrowException_WhenNameIsEmpty() {
        // Arrange
        TenantReq req = new TenantReq("   ", "Description");
        when(userRepo.findById(userId)).thenReturn(Optional.of(owner));

        // Act & Assert
        TenantNameRequiredException exception = assertThrows(TenantNameRequiredException.class,
                () -> tenantService.createOne(userId, req));
        assertNotNull(exception);
    }

    @Test
    void createOne_ShouldUseDefaultDescription_WhenDescriptionIsNull() {
        // Arrange
        TenantReq req = new TenantReq("New Tenant", null);
        when(userRepo.findById(userId)).thenReturn(Optional.of(owner));
        when(tenantRepo.save(any(Tenant.class))).thenAnswer(invocation -> {
            Tenant t = invocation.getArgument(0);
            t.setId(tenantId);
            return t;
        });
        when(accessRepo.save(any(Access.class))).thenAnswer(invocation -> invocation.getArgument(0));
        // Schema manager will be called after commit, so we can't easily verify it in unit tests

        // Act
        TenantResp result = tenantService.createOne(userId, req);

        // Assert
        assertNotNull(result);
        assertEquals("", result.description());
    }

    @Test
    void delete_ShouldDeleteTenant_WhenTenantExists() {
        // Arrange
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));
        doNothing().when(accessRepo).deleteByTenantId(tenantId);
        try {
            doAnswer(invocation -> null).when(schemaManager).dropTenant(tenantId);
        } catch (Exception e) {
            // Mock setup - won't throw in actual call
        }
        doNothing().when(tenantRepo).deleteById(tenantId);

        // Act
        tenantService.delete(tenantId);

        // Assert
        verify(accessRepo).deleteByTenantId(tenantId);
        try {
            verify(schemaManager, times(1)).dropTenant(tenantId);
        } catch (Exception e) {
            // Verify won't throw
        }
        verify(tenantRepo).deleteById(tenantId);
    }

    @Test
    void delete_ShouldThrowException_WhenTenantNotFound() {
        // Arrange
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.empty());

        // Act & Assert
        TenantNotFoundException exception = assertThrows(TenantNotFoundException.class,
                () -> tenantService.delete(tenantId));
        assertTrue(exception.getMessage().contains(tenantId.toString()));
        verify(accessRepo, never()).deleteByTenantId(any());
    }

    @Test
    void delete_ShouldThrowException_WhenSchemaDropFails() {
        // Arrange
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));
        doNothing().when(accessRepo).deleteByTenantId(tenantId);
        try {
            doAnswer(invocation -> { throw new RuntimeException("Schema drop failed"); }).when(schemaManager).dropTenant(tenantId);
        } catch (Exception e) {
            // Mock setup - exception will be caught by service
        }

        // Act & Assert
        InternalException exception = assertThrows(InternalException.class,
                () -> tenantService.delete(tenantId));
        assertTrue(exception.getMessage().contains("Drop schema failed"));
        verify(tenantRepo, never()).deleteById(any());
    }

    @Test
    void get_ShouldTrimName() {
        // Arrange
        tenant.setName("  Test Tenant  ");
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act
        TenantResp result = tenantService.get(tenantId);

        // Assert
        assertEquals("Test Tenant", result.name());
    }

    @Test
    void get_ShouldReturnEmptyString_WhenDescriptionIsNull() {
        // Arrange
        tenant.setDescription(null);
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act
        TenantResp result = tenantService.get(tenantId);

        // Assert
        assertEquals("", result.description());
    }

    @Test
    void get_ShouldTrimName_WhenNameHasSpaces() {
        // Arrange
        tenant.setName("  Test Tenant  ");
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act
        TenantResp result = tenantService.get(tenantId);

        // Assert
        assertEquals("Test Tenant", result.name());
    }

    @Test
    void get_ShouldReturnEmptyString_WhenNameIsNull() {
        // Arrange
        tenant.setName(null);
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act
        TenantResp result = tenantService.get(tenantId);

        // Assert
        assertEquals("", result.name());
    }

    @Test
    void update_ShouldThrowException_WhenNameIsTooLong() {
        // Arrange
        String longName = "a".repeat(121);
        TenantReq req = new TenantReq(longName, "description");
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act & Assert
        assertThrows(TenantNameTooLongException.class,
                () -> tenantService.update(tenantId, req));
    }

    @Test
    void update_ShouldThrowException_WhenDescriptionIsTooLong() {
        // Arrange
        String longDescription = "a".repeat(4001);
        TenantReq req = new TenantReq("Name", longDescription);
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act & Assert
        assertThrows(TenantDescriptionTooLongException.class,
                () -> tenantService.update(tenantId, req));
    }

    @Test
    void update_ShouldPreserveExistingName_WhenNameIsNull() {
        // Arrange
        tenant.setName("Existing Name");
        TenantReq req = new TenantReq(null, "description");
        when(tenantRepo.findById(tenantId)).thenReturn(Optional.of(tenant));

        // Act
        TenantResp result = tenantService.update(tenantId, req);

        // Assert
        assertEquals("Existing Name", result.name());
    }

    @Test
    void createOne_ShouldThrowException_WhenNameIsEmptyAfterTrim() {
        // Arrange
        TenantReq req = new TenantReq("   ", "description");

        // Act & Assert
        assertThrows(TenantNameRequiredException.class,
                () -> tenantService.createOne(userId, req));
    }

    @Test
    void createOne_ShouldUseEmptyString_WhenDescriptionIsNull() {
        // Arrange
        TenantReq req = new TenantReq("Name", null);
        when(userRepo.findById(userId)).thenReturn(Optional.of(owner));
        when(tenantRepo.save(any(Tenant.class))).thenAnswer(invocation -> {
            Tenant t = invocation.getArgument(0);
            t.setId(tenantId);
            return t;
        });
        when(accessRepo.save(any(Access.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        TenantResp result = tenantService.createOne(userId, req);

        // Assert
        assertNotNull(result);
        assertEquals("", result.description());
    }
}

