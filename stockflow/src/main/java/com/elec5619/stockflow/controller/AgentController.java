package com.elec5619.stockflow.controller;


import com.elec5619.stockflow.dto.ConversationMessage;
import com.elec5619.stockflow.service.StockAgent;
import com.elec5619.stockflow.tool.CurrentTenantResolver;
import com.elec5619.stockflow.tool.RedisChatMemoryStore;
import com.elec5619.stockflow.tool.RedisConversationLog;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenants/{tenantId}/agent")
@RequiredArgsConstructor
public class AgentController {

    private final StockAgent agent;
    private final RedisChatMemoryStore memoryStore;
    private final RedisConversationLog conversationLog;

    public record ChatReq(String text) {}
    public record ChatResp(String reply) {}

    private Long requireCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext() != null
                ? SecurityContextHolder.getContext().getAuthentication()
                : null;

        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken
                || !authentication.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("Unauthenticated");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof Long l) {
            return l;
        }
        if (principal instanceof String s) {
            try {
                return Long.parseLong(s);
            } catch (NumberFormatException ex) {
                throw new AuthenticationCredentialsNotFoundException("Invalid principal String: " + s);
            }
        }

        throw new AuthenticationCredentialsNotFoundException(
                "Unsupported principal type: " + principal.getClass().getName());
    }

    private String requireMid(String tenantId) {
        if (tenantId == null || tenantId.isBlank() || tenantId.equals("public")) {
            throw new IllegalArgumentException("Missing tenantId in path");
        }
        Long uid = requireCurrentUserId();
        return tenantId + ":" + uid;
    }

    @PostMapping("/chat")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public ResponseEntity<ChatResp> chat(
            @PathVariable String tenantId,
            @RequestBody ChatReq req
    ) throws JsonProcessingException {
        String mid = requireMid(tenantId);

        String userText = req.text() == null ? "" : "[tenantId=" + tenantId + "] " +req.text().trim();
        conversationLog.append(mid, "user", userText);

        String reply = agent.chat(mid, userText);
        conversationLog.append(mid, "assistant", reply);

        return ResponseEntity.ok(new ChatResp(reply));
    }

    @GetMapping("/conversation")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public List<ConversationMessage> getConversation(
            @PathVariable String tenantId,
            @RequestParam(defaultValue = "0") long start,
            @RequestParam(defaultValue = "-1") long end
    ) throws JsonProcessingException {
        String mid = requireMid(tenantId);
        System.out.println("mid = " + mid);

        var conversationList = conversationLog.list(mid, start, end);
        if (conversationList.isEmpty()) {
            conversationLog.append(mid, "assistant", "Hi, I'm your Intelligent Stock Assistant, how can I help you?");
            conversationList = conversationLog.list(mid, start, end);
        }
        return conversationList;
    }

    @PostMapping("/clear")
    @PreAuthorize("@accessGuard.hasAtLeastRole(#tenantId, T(com.elec5619.stockflow.entity.type.Role).MEMBER)")
    public ResponseEntity<Void> clear(@PathVariable String tenantId) {
        String mid = requireMid(tenantId);
        memoryStore.deleteMessages(mid);
        conversationLog.clear(mid);
        return ResponseEntity.noContent().build();
    }
}


