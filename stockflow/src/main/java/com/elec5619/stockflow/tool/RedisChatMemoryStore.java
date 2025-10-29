package com.elec5619.stockflow.tool;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.*;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class RedisChatMemoryStore implements ChatMemoryStore {

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final String keyPrefix;
    private final Duration ttl;

    private String key(String memoryId) {
        return keyPrefix + memoryId;
    }

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        String json = redis.opsForValue().get(key(memoryId.toString()));
        if (json == null || json.isBlank()) return new ArrayList<>();
        try {
            List<StoredMessage> stored = mapper.readValue(json, new TypeReference<>() {});
            return decode(stored);
        } catch (Exception e) {
            deleteMessages(memoryId);
            return new ArrayList<>();
        }
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        try {
            List<StoredMessage> stored = encode(messages);
            String json = mapper.writeValueAsString(stored);
            if (ttl != null) {
                redis.opsForValue().set(key(memoryId.toString()), json, ttl);
            } else {
                redis.opsForValue().set(key(memoryId.toString()), json);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to save chat memory", e);
        }
    }

    @Override
    public void deleteMessages(Object memoryId) {
        redis.delete(key(memoryId.toString()));
    }

    private List<StoredMessage> encode(List<ChatMessage> messages) {
        List<StoredMessage> out = new ArrayList<>(messages.size());
        for (ChatMessage m : messages) {
            if (m instanceof SystemMessage sm) {
                out.add(StoredMessage.sys(sm.text()));
            } else if (m instanceof UserMessage um) {
                String text = um.hasSingleText() ? um.singleText() : "";
                out.add(StoredMessage.user(text));
            } else if (m instanceof AiMessage am) {
                out.add(StoredMessage.ai(am.text()));
                for (ToolExecutionRequest req : am.toolExecutionRequests()) {
                    out.add(StoredMessage.toolReq(req.id(), req.name(), req.arguments()));
                }
            } else if (m instanceof ToolExecutionResultMessage resMsg) {
                out.add(StoredMessage.toolRes(resMsg.id(), resMsg.toolName(), resMsg.text()));
            }
        }
        return out;
    }

    private List<ChatMessage> decode(List<StoredMessage> stored) {
        List<ChatMessage> out = new ArrayList<>(stored.size());
        AiMessage pendingAssistant = null;

        for (StoredMessage s : stored) {
            switch (s.role) {
                case "system" -> {
                    flushPendingAssistant(out, pendingAssistant);
                    pendingAssistant = null;
                    out.add(SystemMessage.from(nz(s.text)));
                }
                case "user" -> {
                    flushPendingAssistant(out, pendingAssistant);
                    pendingAssistant = null;
                    out.add(UserMessage.from(nz(s.text)));
                }
                case "assistant" -> {
                    flushPendingAssistant(out, pendingAssistant);
                    pendingAssistant = AiMessage.from(nz(s.text));
                }
                case "tool_request" -> {
                    if (pendingAssistant == null) {
                        pendingAssistant = AiMessage.from("");
                    }
                    var req = ToolExecutionRequest.builder()
                            .id(s.toolCallId)
                            .name(s.toolName)
                            .arguments(s.toolArgs)
                            .build();
                    List<ToolExecutionRequest> merged = new ArrayList<>(pendingAssistant.toolExecutionRequests());
                    merged.add(req);
                    pendingAssistant = AiMessage.builder()
                            .text(pendingAssistant.text())
                            .toolExecutionRequests(merged)
                            .build();
                }
                case "tool_result" -> {
                    flushPendingAssistant(out, pendingAssistant);
                    pendingAssistant = null;
                    var req = ToolExecutionRequest.builder()
                            .id(s.toolCallId)
                            .name(s.toolName != null ? s.toolName : "")
                            .arguments(s.toolArgs != null ? s.toolArgs : "{}")
                            .build();
                    out.add(ToolExecutionResultMessage.from(req, s.toolResult != null ? s.toolResult : ""));
                }
            }
        }
        flushPendingAssistant(out, pendingAssistant);
        return out;
    }

    private static void flushPendingAssistant(List<ChatMessage> out, AiMessage pending) {
        if (pending != null) out.add(pending);
    }

    private static String nz(String s) { return s == null ? "" : s; }


    public static final class StoredMessage {
        public String role;
        public String text;
        public String toolName;
        public String toolArgs;
        public String toolCallId;
        public String toolResult;
        public String ts;

        public StoredMessage() {}

        private StoredMessage(String role, String text, String toolName,
                              String toolArgs, String toolCallId, String toolResult) {
            this.role = role;
            this.text = text;
            this.toolName = toolName;
            this.toolArgs = toolArgs;
            this.toolCallId = toolCallId;
            this.toolResult = toolResult;
            this.ts = Instant.now().toString();
        }

        static StoredMessage sys(String text) { return new StoredMessage("system", text, null, null, null, null); }
        static StoredMessage user(String text){ return new StoredMessage("user", text, null, null, null, null); }
        static StoredMessage ai(String text)  { return new StoredMessage("assistant", text, null, null, null, null); }
        static StoredMessage toolReq(String id, String name, String args){
            return new StoredMessage("tool_request", null, name, args, id, null);
        }
        static StoredMessage toolRes(String id, String toolName, String result){
            return new StoredMessage("tool_result", null, toolName, null, id, result);
        }
    }
}