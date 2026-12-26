package com.bench.matcher.controller;

import com.bench.matcher.dto.Dtos.ChatRequest;
import com.bench.matcher.dto.Dtos.ChatResponse;
import com.bench.matcher.service.StaffingTools;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ChatController {
    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatClient chatClient;
    private final StaffingTools tools;

    public ChatController(ChatClient.Builder builder, StaffingTools tools) {
        this.chatClient = builder.build();
        this.tools = tools;
    }

    @PostMapping("/api/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        String rules = "You are a staffing assistant for bench associates and projects. "
                + "Answer only from tool results; never invent people or numbers. "
                + "If a question is not about staffing, politely say you cannot help. "
                + "You cannot select or remove anyone; tell the user to use the portal for that. "
                + "Reply in short plain text without markdown. Today is " + LocalDate.now() + ".";
        try {
            String reply = chatClient.prompt()
                    .system(rules)
                    .user(request.message())
                    .tools(tools)
                    .call()
                    .content();
            return new ChatResponse(reply == null || reply.isBlank() ? "I could not find an answer." : reply);
        } catch (RuntimeException e) {
            log.error("Chat request failed", e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "The chatbot is not available right now. Please try again in a minute.");
        }
    }
}