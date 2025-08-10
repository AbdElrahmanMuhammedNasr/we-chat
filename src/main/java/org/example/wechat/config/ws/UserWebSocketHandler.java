package org.example.wechat.config.ws;

import org.example.wechat.dto.MessageDTO;
import org.example.wechat.model.enumerations.DeliveryStatus;
import org.example.wechat.service.ChatMessageService;
import org.example.wechat.utils.MessageConvert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component

public class UserWebSocketHandler extends TextWebSocketHandler {
    private static final Logger log = LoggerFactory.getLogger(UserWebSocketHandler.class);

    private final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    @Value("${service.instance.channel}")
    private String serviceName;

    private final StringRedisTemplate stringRedisTemplate;

    private final ChatMessageService chatMessageService;

    public UserWebSocketHandler(StringRedisTemplate stringRedisTemplate, ChatMessageService chatMessageService) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.chatMessageService = chatMessageService;
    }


    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String userId = getUserId(session);
        userSessions.put(userId, session);
        stringRedisTemplate.opsForValue().set(userId, serviceName);
        log.info("User connected: {} ", userId);
        chatMessageService.getAllNotSendByUser(userId).forEach(m -> {
            try {
                session.sendMessage(new TextMessage(MessageConvert.convertToString(m)));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        MessageDTO messageConvert = MessageConvert.convert(message);
        String toUser = messageConvert.getTo();
        String userId = messageConvert.getFrom();
        log.info(" {} sent to {} : {}", userId, toUser, messageConvert);
        Optional<WebSocketSession> toUserSession = Optional.ofNullable(userSessions.get(toUser));
        if (toUserSession.isPresent()) {
            toUserSession.get().sendMessage(new TextMessage(MessageConvert.convertToString(messageConvert)));
            chatMessageService.send(messageConvert, DeliveryStatus.RECEIVED);
            return;
        }
        log.info("User  {} not connected on this service instance", toUser);
        Optional<String> serviceInstance = Optional.ofNullable(stringRedisTemplate.opsForValue().get(toUser));
        if (serviceInstance.isPresent()) {


            log.info("sending event to instance: {}", serviceInstance.get());
            stringRedisTemplate.convertAndSend(serviceInstance.get(), MessageConvert.convertToString(messageConvert));
            log.info("no instance: {}", serviceInstance.get());
            return;
        }
        log.info("User {} not connected on any service instance", toUser);
        chatMessageService.send(messageConvert, DeliveryStatus.SENT);

    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = getUserId(session);
        stringRedisTemplate.opsForValue().getAndDelete(userId);
        log.info("User disconnected: ", userId);
    }

    private String getUserId(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri == null) return "unknown";
        return Arrays.stream(uri.getQuery().split("&"))
                .map(q -> q.split("="))
                .filter(pair -> pair[0].equals("userId"))
                .map(pair -> pair[1])
                .findFirst().orElse("unknown");
    }


    public WebSocketSession getUserSessions(String userId) {
        return userSessions.get(userId);
    }
}
