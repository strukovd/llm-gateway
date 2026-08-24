package ru.strukovd.llm.core.model;

import ru.strukovd.llm.core.provider.LlmProvider;

import java.util.List;

// внутренний DTO запроса к LLM
public record LlmRequest(
		LlmProvider provider,
		String model,
		List<LlmMessage> messages
) {
}
