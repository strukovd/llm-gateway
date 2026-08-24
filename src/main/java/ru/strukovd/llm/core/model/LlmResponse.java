package ru.strukovd.llm.core.model;

import ru.strukovd.llm.core.provider.LlmProvider;

// внутренний DTO ответа от LLM
public record LlmResponse(
		LlmProvider provider,
		String model,
		String content,
		String finishReason
) {
}
