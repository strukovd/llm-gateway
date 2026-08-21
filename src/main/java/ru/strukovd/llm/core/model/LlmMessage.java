package ru.strukovd.llm.core.model;

// внутренний DTO одного сообщения внутри запроса
public record LlmMessage(LlmRole role, String content) {
}
