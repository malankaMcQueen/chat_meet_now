//package com.example.matcher.chatService.kafka;
//
//import com.example.matcher.chatService.aspect.AspectAnnotation;
//import com.example.matcher.chatService.service.ChatRoomService2;
//import lombok.AllArgsConstructor;
//import org.springframework.stereotype.Service;
//
//@Service
//@AllArgsConstructor
//public class KafkaConsumerService {
//
//    private final ChatRoomService2 chatRoomService2;
//
////    @AspectAnnotation
////    @KafkaListener(topics = "delete_profile", groupId = "${spring.kafka.consumer.group-id}")
////    public void listenDeleteProfile(String userId) {
////        System.out.println("Received JSON message: " + userId);
////        chatRoomService.deletingAllUserChats(UUID.fromString(userId));
////    }
//
//    @AspectAnnotation
////    @KafkaListener(topics = "join_to_event", groupId = "${spring.kafka.consumer.group-id}")
//    public void listenJoinToEvent(JoinEventMessage joinEventMessage) {
//        System.out.println("Received JSON message: " + joinEventMessage);
//        chatRoomService2.addParticipant(joinEventMessage.getEventId(), joinEventMessage.getUserId());
//    }
//}
