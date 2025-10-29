package com.elec5619.stockflow.tool;

import com.elec5619.stockflow.dto.ConversationMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RedisConversationLog {
    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;


    private String key(String memoryId) {
        return "hf:conv:" + memoryId;
    }

    public void append(String memoryId, String role, String content) throws JsonProcessingException {
        long id = length(memoryId) + 1;
        var msg = new ConversationMessage(
                id, role, content, DateTimeFormatter.ISO_INSTANT.format(Instant.now())
        );
        String json = mapper.writeValueAsString(msg);
        redis.opsForList().rightPush(key(memoryId), json);
    }

    public List<ConversationMessage> list(String memoryId, long start, long end) {
        var raw = redis.opsForList().range(key(memoryId), start, end);
        if (raw == null) return List.of();
        List<ConversationMessage> out = new ArrayList<>(raw.size());
        for (String s : raw) {
            try {
                out.add(mapper.readValue(s, new TypeReference<>() {}));
            } catch (Exception ignore) {}
        }
        return out;
    }

    public long length(String memoryId) {
        Long size = redis.opsForList().size(key(memoryId));
        return size == null ? 0 : size;
    }

    public void clear(String memoryId) { redis.delete(key(memoryId)); }
}
