package com.example.matcher.chatService.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "chat_member", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"chatRoom_id", "userId"})
})
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
@Setter
public class ChatMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private ChatRoom chatRoom;

    private Long userId;

    private Long lastReadMessageId;   // для unread

    private Instant joinedAt;
}