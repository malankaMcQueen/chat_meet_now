package com.example.matcher.chatService.repository;

import com.example.matcher.chatService.model.ChatMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatMemberRepository extends JpaRepository<ChatMember, Long> {

    boolean existsByChatRoomIdAndUserId(Long chatRoomId, Long userId);

    Optional<ChatMember> findByChatRoomIdAndUserId(Long chatRoomId, Long userId);

    List<ChatMember> findByUserId(Long userId);
}