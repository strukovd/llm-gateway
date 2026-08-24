package ru.strukovd.llm.core.provider;

import ru.strukovd.llm.core.model.LlmRequest;
import ru.strukovd.llm.core.model.LlmResponse;

public interface LlmProviderClient {

	/**
	 * Говорит, какой это провайдер
	 */
	LlmProvider getCurrentProvider();

	/**
	 * Выполняет запрос и возвращает общий LlmResponse
	 */
	LlmResponse send(LlmRequest request);
}
