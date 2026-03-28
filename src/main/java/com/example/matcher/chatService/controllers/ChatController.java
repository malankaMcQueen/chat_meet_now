package com.example.matcher.chatService.controllers;

import com.example.matcher.chatService.dto.ChatPreviewDto;
import com.example.matcher.chatService.dto.MessageDto;
import com.example.matcher.chatService.model.ChatRoom;
import com.example.matcher.chatService.service.ChatRoomService;
import com.example.matcher.chatService.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatRoomService chatRoomService;
    private final MessageService messageService;

    // Создание чата при создании мероприятия
    @PostMapping("/create")
    public ResponseEntity<ChatRoom> create(
            @RequestParam Long eventId,
            @RequestParam Long organizerId
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(chatRoomService.create(eventId, organizerId));
    }

    // Добавление участника
    @PostMapping("/addParticipant")
    public ResponseEntity<Void> addParticipant(
            @RequestParam Long eventId,
            @RequestParam Long newParticipantId
    ) {
        chatRoomService.addParticipant(eventId, newParticipantId);
        return ResponseEntity.ok().build();
    }

    // Получение списка чатов пользователя
    @GetMapping("/my")
    public ResponseEntity<List<ChatPreviewDto>> getMyChats(
    ) {
        return ResponseEntity.ok(
                chatRoomService.getUserChats()
        );
    }

    // Получение истории сообщений
    @GetMapping("/{chatId}/history")
    public ResponseEntity<List<MessageDto>> getHistory(
            @PathVariable Long chatId,
//            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(
                messageService.getChatHistory(chatId, page, size)
        );
    }

    // Отметить как прочитанное
    @PostMapping("/{chatId}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long chatId,
            @RequestParam Long userId,
            @RequestParam Long lastMessageId
    ) {
        chatRoomService.markAsRead(chatId, userId);
        return ResponseEntity.ok().build();
    }
}