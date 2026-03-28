package com.example.matcher.chatService.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.Value;

@Value
public class ChatMessageRequest {
     Long chatId;
     String content;
}