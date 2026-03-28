package com.example.matcher.chatService.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
@AllArgsConstructor
public class MessageDto {

    Long id;
    Long chatId;
    Long senderId;
    String content;
    LocalDateTime createdAt;
}