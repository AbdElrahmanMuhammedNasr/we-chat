package org.example.wechat.repository;

import org.example.wechat.model.ChatMessage;
import org.example.wechat.model.enumerations.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {
    List<ChatMessage> findByToUserAndDeliveryStatus(String toUser, DeliveryStatus deliveryStatus);


}