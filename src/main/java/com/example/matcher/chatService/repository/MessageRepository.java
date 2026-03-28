package com.example.matcher.chatService.repository;

import com.example.matcher.chatService.model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    Page<Message> findByChatRoomIdOrderByCreatedAtDesc(
            Long chatId,
            Pageable pageable
    );

    @Query("""
        SELECT m FROM Message m
        WHERE m.chatRoom.id = :chatId
        ORDER BY m.createdAt DESC
        LIMIT 1
    """)
    Optional<Message> findLastMessage(@Param("chatId") Long chatId);


    @Query("""
        SELECT m FROM Message m
        WHERE m.chatRoom.id = :chatId
        ORDER BY m.createdAt DESC
    """)
    List<Message> findLastMessage(@Param("chatId") Long chatId, Pageable pageable);

    @Query("""
        SELECT COUNT(m)
        FROM Message m
        WHERE m.chatRoom.id = :chatId
        AND m.id > :lastReadId
    """)
    long countUnread(@Param("chatId") Long chatId,
                     @Param("lastReadId") Long lastReadId);
}