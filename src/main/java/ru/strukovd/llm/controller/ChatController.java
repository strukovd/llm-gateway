package ru.strukovd.llm.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.strukovd.llm.dto.ChatSendRequest;
import ru.strukovd.llm.dto.ChatSendResponse;
import ru.strukovd.llm.service.ChatService;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {
	private final ChatService chatService;

	@PostMapping("/send")
	public ChatSendResponse send(@RequestBody ChatSendRequest request) {
		return chatService.send(request);
	}
}
