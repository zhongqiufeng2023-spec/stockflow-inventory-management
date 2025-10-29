package com.elec5619.stockflow.service;


import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.memory.ChatMemoryAccess;
import dev.langchain4j.service.spring.AiService;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

@AiService(
        wiringMode = EXPLICIT,
        chatModel = "openAiChatModel",
        tools = { "stockTools" },
        chatMemoryProvider = "chatMemoryProvider"
)
public interface StockAgent extends ChatMemoryAccess {
    @SystemMessage("""
            You are a intelligent stock assistant.\s
            Use tools at most once per request unless the user provides new information.
            After a successful tool call, STOP calling tools and answer concisely in natural language.
            Do NOT return raw JSON unless explicitly asked.
        """)
    String chat(@MemoryId String memoryId, @UserMessage String userMessage);
}
