package ru.strukovd.llm.dto;

public record ChatSendResponse(
		String provider,
		String model,
		String message
) {
}
