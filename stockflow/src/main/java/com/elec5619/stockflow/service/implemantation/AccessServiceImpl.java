package com.elec5619.stockflow.service.implemantation;

import com.elec5619.stockflow.dto.AccessDto;
import com.elec5619.stockflow.dto.PagedResult;
import com.elec5619.stockflow.dto.SearchRequest;
import com.elec5619.stockflow.entity.Access;
import com.elec5619.stockflow.entity.Tenant;
import com.elec5619.stockflow.entity.User;
import com.elec5619.stockflow.entity.type.Role;
import com.elec5619.stockflow.repository.AccessRepository;
import com.elec5619.stockflow.repository.TenantRepository;
import com.elec5619.stockflow.repository.UserRepository;
import com.elec5619.stockflow.service.AccessService;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccessServiceImpl implements AccessService {

    private final AccessRepository accessRepo;
    private final UserRepository userRepo;
    private final TenantRepository tenantRepo;
    private final StringRedisTemplate redisTemplate;


    @Override
    public Role getRole(Long userId, Long tenantId) {
        String key = roleKey(tenantId, userId);
        String cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            if ("-".equals(cached)) {
                throw new AccessDeniedException("User has no role in the tenant: user=" + userId + ", tenant=" + tenantId);
            }
            return Role.valueOf(cached);
        }

        var roleOpt = accessRepo.findByTenant_IdAndUser_Id(tenantId, userId).map(Access::getRole);
        if (roleOpt.isPresent()) {
            long ttl = 60 + ThreadLocalRandom.current().nextLong(31);
            redisTemplate.opsForValue().set(key, roleOpt.get().name(), ttl, TimeUnit.SECONDS);
            return roleOpt.get();
        } else {
            redisTemplate.opsForValue().set(key, "-", 30, TimeUnit.SECONDS);
            throw new AccessDeniedException("User has no role in the tenant: user=" + userId + ", tenant=" + tenantId);
        }
    }


    @Override
    public List<String> getTenantNames(Long userId) {
        return accessRepo.findTenantNamesByUserId(userId);
    }


    @Override
    public PagedResult<AccessDto> search(Long tenantId, SearchRequest request) {
        int pageIndex = Optional.ofNullable(request.paginationModel()).map(SearchRequest.PaginationModel::page).orElse(0);
        int pageSize  = Optional.ofNullable(request.paginationModel()).map(SearchRequest.PaginationModel::pageSize).orElse(10);
        Pageable pageable = PageRequest.of(pageIndex, pageSize, toSort(request.sortModel()));

        Specification<Access> spec = Specification.allOf(
                byTenant(tenantId),
                applyFilters(request.filterModel())
        );

        Page<Access> page = accessRepo.findAll(spec, pageable);

        List<AccessDto> items = page.getContent().stream()
                .map(a -> new AccessDto(
                        a.getUser().getId(),
                        a.getUser().getName(),
                        a.getUser().getEmail(),
                        a.getRole()))
                .toList();

        return new PagedResult<>(items, page.getTotalElements());
    }

    @Override
    @Transactional
    public AccessDto createOne(Long tenantId, AccessDto body) {
        String name = trimToEmpty(body.name());
        String email = normalizeEmail(body.email());
        Role role = Objects.requireNonNull(body.role(), "role is required");

        if (name.isEmpty())  throw unprocessable("name is required");
        if (email.isEmpty()) throw unprocessable("email is required");
        if (isInvalidEmail(email)) throw unprocessable("email is invalid");

        Tenant tenant = tenantRepo.findById(tenantId)
                .orElseThrow(() -> notFound("Tenant not found"));

        User user = userRepo.findByEmailIgnoreCase(email).orElseThrow(() -> notFound("User not found"));

        if (accessRepo.existsByUser_IdAndTenant_Id(user.getId(), tenantId)) {
            throw conflict("User already in the tenant");
        }

        Access membership = new Access();
        membership.setTenant(tenant);
        membership.setUser(user);
        membership.setRole(role);
        accessRepo.saveAndFlush(membership);

        afterCommit(() -> evictRoleCache(tenantId, user.getId()));
        return new AccessDto(user.getId(), user.getName(), user.getEmail(), role);
    }

    @Override
    @Transactional
    public AccessDto updateOne(Long tenantId, Long userId, AccessDto patch) {
        Access membership = accessRepo.findByTenant_IdAndUser_Id(tenantId, userId)
                .orElseThrow(() -> notFound("Access row not found"));

        User user = membership.getUser();

        if (patch.name() != null) {
            String nextName = trimToEmpty(patch.name());
            if (nextName.isEmpty()) throw unprocessable("name is required");
            user.setName(nextName);
        }
        if (patch.email() != null) {
            String nextEmail = normalizeEmail(patch.email());
            if (nextEmail.isEmpty()) throw unprocessable("email is required");
            if (isInvalidEmail(nextEmail)) throw unprocessable("email is invalid");

            boolean emailTaken = userRepo.existsByEmailIgnoreCaseAndIdNot(nextEmail, user.getId());
            if (emailTaken) throw conflict("email already exists");
            user.setEmail(nextEmail);
        }
        if (patch.role() != null) {
            if (membership.getRole() == Role.OWNER) {
                throw new AccessDeniedException("Owner role cannot be modified");
            }
            membership.setRole(patch.role());
        }

        afterCommit(() -> evictRoleCache(tenantId, user.getId()));
        return new AccessDto(user.getId(), user.getName(), user.getEmail(), membership.getRole());
    }

    @Override
    @Transactional
    public void deleteOne(Long tenantId, Long userId) {
        Access membership = accessRepo.findByTenant_IdAndUser_Id(tenantId, userId)
                .orElseThrow(() -> notFound("Access row not found"));

        if (membership.getRole() == Role.OWNER) {
            throw new AccessDeniedException("Owner cannot be removed from tenant");
        }

        accessRepo.deleteByTenant_IdAndUser_Id(tenantId, userId);
        afterCommit(() -> evictRoleCache(tenantId, userId));
    }

    private static Specification<Access> byTenant(Long tenantId) {
        return (root, query, cb) -> cb.equal(root.get("tenant").get("id"), tenantId);
    }

    private static Specification<Access> applyFilters(SearchRequest.FilterModel filterModel) {
        if (filterModel == null) return null;

        return (root, query, cb) -> {
            Join<Object, Object> userJoin = root.join("user");
            List<Predicate> andPredicates = new ArrayList<>();

            if (filterModel.items() != null) {
                for (SearchRequest.FilterItem it : filterModel.items()) {
                    if (it == null || it.field() == null || it.value() == null) continue;

                    String field = it.field();
                    String operator = Optional.ofNullable(it.operator()).orElse("contains");
                    String rawValue = String.valueOf(it.value()).trim();

                    Path<?> path = switch (field) {
                        case "name" -> userJoin.get("name");
                        case "email" -> userJoin.get("email");
                        case "role" -> root.get("role");
                        case "id" -> userJoin.get("id");
                        default -> null;
                    };
                    if (path == null) continue;

                    Predicate p;
                    if ("role".equals(field)) {
                        p = cb.equal(path, Role.valueOf(rawValue));
                    } else if ("id".equals(field)) {
                        Long n = tryParseLong(rawValue);
                        if (n == null) continue;
                        @SuppressWarnings("unchecked")
                        Path<Long> idPath = (Path<Long>) path;
                        p = switch (operator) {
                            case ">" -> cb.greaterThan(idPath, n);
                            case "<" -> cb.lessThan(idPath, n);
                            default -> cb.equal(idPath, n);
                        };
                    } else {
                        Expression<String> lowerExpr = cb.lower(path.as(String.class));
                        String qv = rawValue.toLowerCase(Locale.ROOT);
                        p = switch (operator) {
                            case "equals" -> cb.equal(lowerExpr, qv);
                            case "startsWith" -> cb.like(lowerExpr, qv + "%");
                            case "endsWith" -> cb.like(lowerExpr, "%" + qv);
                            default -> cb.like(lowerExpr, "%" + qv + "%"); // contains
                        };
                    }
                    andPredicates.add(p);
                }
            }

            if (filterModel.quickFilterValues() != null && !filterModel.quickFilterValues().isEmpty()) {
                List<String> terms = filterModel.quickFilterValues().stream()
                        .map(String::valueOf).map(String::trim).filter(s -> !s.isEmpty()).toList();
                if (!terms.isEmpty()) {
                    List<Predicate> orGroup = new ArrayList<>();
                    for (String term : terms) {
                        String like = "%" + term.toLowerCase(Locale.ROOT) + "%";
                        orGroup.add(cb.like(cb.lower(userJoin.get("name")), like));
                        orGroup.add(cb.like(cb.lower(userJoin.get("email")), like));
                        orGroup.add(cb.like(cb.lower(root.get("role").as(String.class)), like));
                    }
                    andPredicates.add(cb.or(orGroup.toArray(Predicate[]::new)));
                }
            }

            return andPredicates.isEmpty() ? null : cb.and(andPredicates.toArray(Predicate[]::new));
        };
    }

    private static Sort toSort(List<SearchRequest.SortItem> items) {
        if (items == null || items.isEmpty()) return Sort.unsorted();
        List<Sort.Order> orders = new ArrayList<>();
        for (SearchRequest.SortItem s : items) {
            if (s == null || s.field() == null) continue;
            String mapped = switch (s.field()) {
                case "name" -> "user.name";
                case "email" -> "user.email";
                case "role" -> "role";
                case "id" -> "user.id";
                default -> null;
            };
            if (mapped == null) continue;
            Sort.Direction dir = "desc".equalsIgnoreCase(s.sort()) ? Sort.Direction.DESC : Sort.Direction.ASC;
            orders.add(new Sort.Order(dir, mapped));
        }
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }

    private static String normalizeEmail(String email) {
        if (email == null) throw new IllegalArgumentException("userEmail must not be null");
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String trimToEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    private static boolean isInvalidEmail(String email) {
        return !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    private static Long tryParseLong(String value) {
        try { return Long.valueOf(value); } catch (Exception e) { return null; }
    }

    private static String roleKey(long tenantId, long userId) {
        return String.format("access:role:v1:{%d}:%d", tenantId, userId);
    }

    private void evictRoleCache(Long tenantId, Long userId) {
        redisTemplate.delete(roleKey(tenantId, userId));
    }

    private static void afterCommit(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { action.run(); }
        });
    }

    private static ResponseStatusException notFound(String msg) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, msg);
    }

    private static ResponseStatusException conflict(String msg) {
        return new ResponseStatusException(HttpStatus.CONFLICT, msg);
    }

    private static ResponseStatusException unprocessable(String msg) {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, msg);
    }
}
