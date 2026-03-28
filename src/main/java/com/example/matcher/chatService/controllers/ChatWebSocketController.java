package com.example.matcher.chatService.controllers;

import com.example.matcher.chatService.dto.ChatMessageRequest;
import com.example.matcher.chatService.dto.ReadMessageRequest;
import com.example.matcher.chatService.service.ChatRoomService;
import com.example.matcher.chatService.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ChatWebSocketController {

    private final MessageService messageService;
    private final ChatRoomService chatRoomService;

    // Отправка сообщения
    @MessageMapping("/chat/send")
    public void send(
//            @DestinationVariable Long chatId,
            ChatMessageRequest request,
            Principal principal
    ) {
        Long userId = Long.parseLong(principal.getName());
        log.info("Send message in chatId: {}. UserId: {}", request.getChatId(), userId);

        messageService.sendMessage(
                request.getChatId(),
                userId,
                request.getContent()
        );
    }

    // READ событие
    @MessageMapping("/chat/read")
    public void read(
            ReadMessageRequest request,
            Principal principal
    ) {
        Long userId = Long.parseLong(principal.getName());

        chatRoomService.markAsRead(
                request.getChatId(),
                userId
        );
    }
}