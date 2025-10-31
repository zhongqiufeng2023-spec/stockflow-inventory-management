package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.service.AccessService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccessControllerTest {
    private AccessService service;
    private MockMvc mvc;
    private ObjectMapper om;

    @BeforeEach
    void setup() {
        service = mock(AccessService.class);
        AccessController controller = new AccessController(service);
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new PrincipalResolver())
                .build();
        om = new ObjectMapper();
    }

    static class PrincipalResolver implements HandlerMethodArgumentResolver {
        @Override
        public boolean supportsParameter(MethodParameter parameter) {
            return parameter.hasParameterAnnotation(AuthenticationPrincipal.class)
                    && parameter.getParameterType().equals(Long.class);
        }
        @Override
        public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
            String v = webRequest.getHeader("X-Principal-Id");
            return v == null ? null : Long.valueOf(v);
        }
    }

    @Test
    void listTenants_Search_Create_Update_Delete_ShouldDelegate() throws Exception {
        when(service.listMyTenants(1L)).thenReturn(List.of());
        mvc.perform(get("/api/tenants").header("X-Principal-Id", "1"))
                .andExpect(status().isOk());

        SearchReq req = new SearchReq(null, null, null);
        when(service.search(eq(9L), any(SearchReq.class))).thenReturn(new PagedResult<>(List.of(), 0));
        mvc.perform(post("/api/tenants/9/access/search").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(req)))
                .andExpect(status().isOk());

        AccessReq areq = new AccessReq("a@b.com", com.elec5619.stockflow.entity.type.Role.MEMBER);
        AccessResp aresp = new AccessResp(2L, "n", "a@b.com", com.elec5619.stockflow.entity.type.Role.MEMBER);
        when(service.createOne(eq(9L), any(AccessReq.class))).thenReturn(aresp);
        mvc.perform(post("/api/tenants/9/access").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(areq)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tenants/9/access/2"));

        when(service.updateOne(eq(9L), eq(1L), any(AccessResp.class))).thenReturn(aresp);
        mvc.perform(patch("/api/tenants/9/access/1").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(aresp)))
                .andExpect(status().isOk());

        mvc.perform(delete("/api/tenants/9/access/1"))
                .andExpect(status().isNoContent());
        verify(service).deleteOne(9L, 1L);
    }

    @Test
    void listTenants_ShouldThrow_WhenPrincipalMissing() throws Exception {
        org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () ->
                mvc.perform(get("/api/tenants")).andReturn()
        );
    }
}


