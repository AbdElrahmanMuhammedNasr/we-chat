package org.example.wechat.service;

import org.example.wechat.dto.MessageDTO;
import org.example.wechat.model.enumerations.DeliveryStatus;

import java.util.List;

public interface ChatMessageService {

    void send(MessageDTO message , DeliveryStatus deliveryStatus);
    List<MessageDTO> getAllNotSendByUser(String userId);

}
