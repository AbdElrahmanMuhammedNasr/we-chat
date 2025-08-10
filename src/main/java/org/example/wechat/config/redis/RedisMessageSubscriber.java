package org.example.wechat.config.redis;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.wechat.config.ws.UserWebSocketHandler;
import org.example.wechat.dto.MessageDTO;
import org.example.wechat.model.enumerations.DeliveryStatus;
import org.example.wechat.service.ChatMessageService;
import org.example.wechat.utils.MessageConvert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cglib.core.Converter;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;

@Component
public class RedisMessageSubscriber implements MessageListener {
    private static final Logger log = LoggerFactory.getLogger(RedisMessageSubscriber.class);


    private final UserWebSocketHandler userWebSocketHandler;
    private final ChatMessageService chatMessageService;

    public RedisMessageSubscriber(UserWebSocketHandler userWebSocketHandler, ChatMessageService chatMessageService) {
        this.userWebSocketHandler = userWebSocketHandler;
        this.chatMessageService = chatMessageService;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String channel = new String(message.getChannel());
        String body = new String(message.getBody());
        log.info("📩 Message received on channel [  {} ]: {}", channel, body);

        try {
            MessageDTO messageDTO = MessageConvert.convertToMessageFromString(body);
            WebSocketSession session = userWebSocketHandler.getUserSessions(messageDTO.getTo());
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(body));
            }
            chatMessageService.send(messageDTO, DeliveryStatus.RECEIVED);

        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}