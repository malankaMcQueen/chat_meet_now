package com.example.matcher.chatService.service;

import com.example.matcher.chatService.dto.ChatPreviewDto;
import com.example.matcher.chatService.model.ChatMember;
import com.example.matcher.chatService.model.ChatRoom;
import com.example.matcher.chatService.model.Message;
import com.example.matcher.chatService.repository.ChatMemberRepository;
import com.example.matcher.chatService.repository.ChatRoomRepository;
import com.example.matcher.chatService.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatMemberRepository chatMemberRepository;
    private final MessageRepository messageRepository;

    // Создание чата при создании мероприятия
    public ChatRoom create(Long eventId, Long organizerId) {

        if (chatRoomRepository.findByEventId(eventId).isPresent()) {
            throw new IllegalStateException("Chat already exists");
        }

        ChatRoom chat = new ChatRoom();
        chat.setEventId(eventId);
        chat.setCreatedAt(LocalDateTime.now());
        chat.setOrganizerId(organizerId);

        chatRoomRepository.save(chat);

        ChatMember member = new ChatMember();
        member.setChatRoom(chat);
        member.setUserId(organizerId);
        member.setJoinedAt(Instant.now());
        member.setLastReadMessageId(0L);

        chatMemberRepository.save(member);

        return chat;
    }

    // Добавление участника
    public void addParticipant(Long eventId, Long userId) {

        ChatRoom chat = chatRoomRepository.findByEventId(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Chat not found"));

        if (chatMemberRepository.existsByChatRoomIdAndUserId(chat.getId(), userId)) {
            return;
        }

        ChatMember member = new ChatMember();
        member.setChatRoom(chat);
        member.setUserId(userId);
        member.setJoinedAt(Instant.now());
        member.setLastReadMessageId(0L);

        chatMemberRepository.save(member);
    }

    // Список чатов пользователя
    @Transactional(readOnly = true)
    public List<ChatPreviewDto> getUserChats() {
        Long userId = JwtService.getUserId();

        List<ChatMember> memberships =
                chatMemberRepository.findByUserId(userId);

        List<ChatPreviewDto> result = new ArrayList<>();

        for (ChatMember member : memberships) {

            Long chatId = member.getChatRoom().getId();

            List<Message> lastMessageList =
                    messageRepository.findLastMessage(
                            chatId,
                            PageRequest.of(0,1)
                    );

            Message lastMessage = lastMessageList.isEmpty()
                    ? null
                    : lastMessageList.get(0);

            long unread = 0;

            if (member.getLastReadMessageId() != null) {
                unread = messageRepository.countUnread(
                        chatId,
                        member.getLastReadMessageId()
                );
            }

            result.add(
                    new ChatPreviewDto(
                            chatId,
                            member.getChatRoom().getEventId(),
                            lastMessage != null ? lastMessage.getContent() : null,
                            lastMessage != null ? lastMessage.getCreatedAt() : null,
                            unread
                    )
            );
        }

        return result;
    }

    // Обновление прочитанного
    public void markAsRead(Long chatId, Long userId) {

        ChatMember member =
                chatMemberRepository
                        .findByChatRoomIdAndUserId(chatId, userId)
                        .orElseThrow();

        Optional<Message> lastMessage = messageRepository.findLastMessage(chatId);
        if (lastMessage.isPresent()) {
            member.setLastReadMessageId(lastMessage.get().getId());
            chatMemberRepository.save(member);
        }
    }
}