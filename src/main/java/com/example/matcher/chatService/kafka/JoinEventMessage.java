package com.example.matcher.chatService.kafka;

import lombok.Value;

@Value
public class JoinEventMessage {
    Long eventId;

    Long userId;
}
