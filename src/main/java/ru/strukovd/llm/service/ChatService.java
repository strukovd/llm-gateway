package ru.strukovd.llm.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.strukovd.llm.core.model.LlmMessage;
import ru.strukovd.llm.core.model.LlmRequest;
import ru.strukovd.llm.core.model.LlmResponse;
import ru.strukovd.llm.core.model.LlmRole;
import ru.strukovd.llm.core.provider.LlmProvider;
import ru.strukovd.llm.dto.ChatSendRequest;
import ru.strukovd.llm.dto.ChatSendResponse;
import ru.strukovd.llm.provider.gemini.GeminiClient;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

	private final GeminiClient geminiClient;

	public ChatSendResponse send(ChatSendRequest request) {
		LlmRequest llmRequest = new LlmRequest(
				LlmProvider.GEMINI,
				null,
				List.of(new LlmMessage(LlmRole.USER, request.message()))
		);

		LlmResponse llmResponse = geminiClient.send(llmRequest);

		return new ChatSendResponse(
				llmResponse.provider().name(),
				llmResponse.model(),
				llmResponse.content()
		);
	}
}
