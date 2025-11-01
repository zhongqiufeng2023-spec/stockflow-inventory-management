package com.elec5619.stockflow.controller;

import com.elec5619.stockflow.dto.ConversationMessage;
import com.elec5619.stockflow.controller.AgentController.ChatReq;
import com.elec5619.stockflow.controller.AgentController.ChatResp;
import com.elec5619.stockflow.service.StockAgent;
import com.elec5619.stockflow.tool.RedisChatMemoryStore;
import com.elec5619.stockflow.tool.RedisConversationLog;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AgentControllerTest {
    private StockAgent agent;
    private RedisChatMemoryStore memory;
    private RedisConversationLog log;
    private MockMvc mvc;
    private ObjectMapper om;

    @BeforeEach
    void setup() {
        agent = mock(StockAgent.class);
        memory = mock(RedisChatMemoryStore.class);
        log = mock(RedisConversationLog.class);
        AgentController c = new AgentController(agent, memory, log);
        mvc = MockMvcBuilders.standaloneSetup(c).build();
        om = new ObjectMapper();
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(100L, null, "ROLE_USER"));
    }

    @Test
    void chat_ShouldLogAndReply() throws Exception {
        when(agent.chat(anyString(), anyString())).thenReturn("ok");
        mvc.perform(post("/api/tenants/1/agent/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(new ChatReq("hi"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("ok"));
        verify(agent).chat(contains("1:"), contains("hi"));
    }

    @Test
    void getConversation_ShouldReturnList() throws Exception {
        when(log.list(anyString(), anyLong(), anyLong())).thenReturn(List.of(new ConversationMessage(1L, "assistant", "hello", "now")));
        mvc.perform(get("/api/tenants/1/agent/conversation"))
                .andExpect(status().isOk());
        verify(log).list(contains("1:"), anyLong(), anyLong());
    }

    @Test
    void clear_ShouldNoContent() throws Exception {
        mvc.perform(post("/api/tenants/1/agent/clear"))
                .andExpect(status().isNoContent());
        verify(memory).deleteMessages(contains("1:"));
        verify(log).clear(contains("1:"));
    }

    @Test
    void chat_ShouldThrow_WhenUnauthenticated() throws Exception {
        // Clear auth
        SecurityContextHolder.clearContext();
        org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () ->
                mvc.perform(post("/api/tenants/1/agent/chat")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(om.writeValueAsString(new ChatReq("hi"))))
                        .andReturn()
        );
    }

    @Test
    void getConversation_ShouldSeedGreetingWhenEmpty() throws Exception {
        when(log.list(anyString(), anyLong(), anyLong()))
                .thenReturn(List.of())
                .thenReturn(List.of(new ConversationMessage(1L, "assistant", "seed", "now")));
        mvc.perform(get("/api/tenants/1/agent/conversation"))
                .andExpect(status().isOk());
        verify(log).append(contains("1:"), eq("assistant"), anyString());
        verify(log, atLeast(2)).list(contains("1:"), anyLong(), anyLong());
    }

    @Test
    void endpoints_ShouldRejectPublicOrBlankTenantId() throws Exception {
        org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () ->
                mvc.perform(post("/api/tenants/ /agent/chat").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(new ChatReq("x")))).andReturn()
        );
        org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () ->
                mvc.perform(post("/api/tenants/public/agent/chat").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(new ChatReq("x")))).andReturn()
        );
    }

    @Test
    void getConversation_ShouldAcceptRangeParameters() throws Exception {
        when(log.list(anyString(), anyLong(), anyLong())).thenReturn(List.of(new ConversationMessage(1L, "assistant", "ok", "now")));
        mvc.perform(get("/api/tenants/1/agent/conversation").param("start","5").param("end","10"))
                .andExpect(status().isOk());
        verify(log).list(contains("1:"), eq(5L), eq(10L));
    }
}
