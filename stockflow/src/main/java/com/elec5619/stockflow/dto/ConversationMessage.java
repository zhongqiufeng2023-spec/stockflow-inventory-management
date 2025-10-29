package com.elec5619.stockflow.dto;

public record ConversationMessage(
        long id,
        String role,
        String content,
        String createdAt
) {}
