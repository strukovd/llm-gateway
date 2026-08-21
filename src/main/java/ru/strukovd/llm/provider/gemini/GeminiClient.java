package ru.strukovd.llm.provider.gemini;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Component;
import ru.strukovd.llm.core.model.LlmMessage;
import ru.strukovd.llm.core.model.LlmRequest;
import ru.strukovd.llm.core.model.LlmResponse;
import ru.strukovd.llm.core.provider.LlmProvider;
import ru.strukovd.llm.core.provider.LlmProviderClient;

import java.util.List;

@Component
public class GeminiClient implements LlmProviderClient {
	private final ChatModel chatModel;
	public GeminiClient(ChatModel chatModel) {
		this.chatModel = chatModel;
	}

	@Override
	public LlmProvider getCurrentProvider() {
		return LlmProvider.GEMINI;
	}

	@Override
	public LlmResponse send(LlmRequest request) {
		ChatResponse response = chatModel.call(new Prompt(toSpringAiMessages(request.messages())));
		Generation result = response.getResult();

		return new LlmResponse(
				getCurrentProvider(),
				response.getMetadata().getModel(),
				result.getOutput().getText(),
				result.getMetadata().getFinishReason()
		);
	}

	private List<Message> toSpringAiMessages(List<LlmMessage> messages) {
		return messages.stream()
				.map(this::toSpringAiMessage)
				.toList();
	}

	private Message toSpringAiMessage(LlmMessage message) {
		return switch (message.role()) {
			case SYSTEM -> new SystemMessage(message.content());
			case USER -> new UserMessage(message.content());
			case ASSISTANT -> new AssistantMessage(message.content());
		};
	}
}
