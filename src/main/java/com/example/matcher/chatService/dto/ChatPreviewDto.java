package com.example.matcher.chatService.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ChatPreviewDto {

    private Long chatId;
    private Long eventId;
    private String lastMessage;
    private LocalDateTime lastMessageTime;
    private long unreadCount;
}