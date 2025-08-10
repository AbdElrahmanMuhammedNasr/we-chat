package org.example.wechat.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.wechat.dto.MessageDTO;
import org.example.wechat.model.ChatMessage;
import org.example.wechat.model.enumerations.DeliveryStatus;
import org.example.wechat.repository.ChatMessageRepository;
import org.example.wechat.service.ChatMessageService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ChatMessageImpl implements ChatMessageService {
    private final ChatMessageRepository chatMessageRepository;

    public ChatMessageImpl(ChatMessageRepository chatMessageRepository) {
        this.chatMessageRepository = chatMessageRepository;
    }

    @Override
    public void send(MessageDTO message, DeliveryStatus deliveryStatus) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setToUser(message.getTo());
        chatMessage.setFromUser(message.getFrom());
        chatMessage.setContent(message.getMessage());
        chatMessage.setTimestamp(Instant.now());
        chatMessage.setDeliveryStatus(deliveryStatus);
        chatMessageRepository.save(chatMessage);
    }

    @Override
    public List<MessageDTO> getAllNotSendByUser(String userId) {
        List<ChatMessage> byToUserAndDeliveryStatus = chatMessageRepository.findByToUserAndDeliveryStatus(userId, DeliveryStatus.SENT);
        List<MessageDTO> list = byToUserAndDeliveryStatus.stream().map(cm -> new MessageDTO(cm.getFromUser(), cm.getToUser(), cm.getContent())).toList();

        List<ChatMessage> receivedMessage = byToUserAndDeliveryStatus.stream().peek(sm -> {
            sm.setDeliveryStatus(DeliveryStatus.RECEIVED);
        }).toList();
        chatMessageRepository.saveAll(receivedMessage);
        return list;
    }
}
