package com.example.matcher.chatService.service;

import com.example.matcher.chatService.dto.MessageDto;
import com.example.matcher.chatService.model.ChatMember;
import com.example.matcher.chatService.model.ChatRoom;
import com.example.matcher.chatService.model.Message;
import com.example.matcher.chatService.repository.ChatMemberRepository;
import com.example.matcher.chatService.repository.ChatRoomRepository;
import com.example.matcher.chatService.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatMemberRepository chatMemberRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public void sendMessage(Long chatId,
                            Long senderId,
                            String content) {

        ChatMember sender = chatMemberRepository.findByChatRoomIdAndUserId(chatId, senderId).orElseThrow(()
                -> new AccessDeniedException("Not member"));

        ChatRoom chat = chatRoomRepository
                .findById(chatId)
                .orElseThrow();

        Message message = new Message();
        message.setChatRoom(chat);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setCreatedAt(LocalDateTime.now());

        message = messageRepository.save(message);

        sender.setLastReadMessageId(message.getId());
        chatMemberRepository.save(sender);

        chat.setLastMessageAt(LocalDateTime.now());
        chatRoomRepository.save(chat);

        MessageDto messageDto = MessageDto.builder()
                .id(message.getId())
                .chatId(chatId)
                .senderId(message.getSenderId())
                .content(message.getContent())
                .createdAt(message.getCreatedAt())
                .build();
        messagingTemplate.convertAndSend(
                "/topic/chat/" + chatId,
                messageDto
        );
    }

    @Transactional(readOnly = true)
    public List<MessageDto> getChatHistory(
            Long chatId,
            int page,
            int size
    ) {
        Long userId = JwtService.getUserId();
        if (!chatMemberRepository
                .existsByChatRoomIdAndUserId(chatId, userId)) {
            throw new AccessDeniedException("Not member");
        }

        Page<Message> messages =
                messageRepository.findByChatRoomIdOrderByCreatedAtDesc(
                        chatId,
                        PageRequest.of(page, size)
                );

        return messages.stream()
                .map(m -> new MessageDto(
                        m.getId(),
                        chatId,
                        m.getSenderId(),
                        m.getContent(),
                        m.getCreatedAt()
                ))
                .toList();
    }
}