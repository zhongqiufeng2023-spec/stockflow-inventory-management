package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.*;
import com.elec5619.stockflow.service.TenantService;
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

import java.time.Instant;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TenantControllerTest {
    private TenantService service;
    private MockMvc mvc;
    private ObjectMapper om;

    @BeforeEach
    void setup() {
        service = mock(TenantService.class);
        TenantController controller = new TenantController(service);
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
    void get_Update_Delete_Create_ShouldDelegate() throws Exception {
        TenantResp resp = new TenantResp(5L, "t", "d");
        when(service.get(5L)).thenReturn(resp);
        when(service.update(eq(5L), any(TenantReq.class))).thenReturn(resp);
        when(service.createOne(eq(100L), any(TenantReq.class))).thenReturn(resp);

        mvc.perform(get("/api/tenants/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));

        TenantReq req = new TenantReq("t", "d");
        mvc.perform(patch("/api/tenants/5").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk());

        mvc.perform(post("/api/tenants").contentType(MediaType.APPLICATION_JSON)
                        .header("X-Principal-Id", "100")
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));

        mvc.perform(delete("/api/tenants/5"))
                .andExpect(status().isNoContent());

        verify(service).delete(5L);
    }
}


