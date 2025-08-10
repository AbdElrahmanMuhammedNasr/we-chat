package org.example.wechat.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.experimental.UtilityClass;
import org.example.wechat.dto.MessageDTO;
import org.springframework.web.socket.TextMessage;

@UtilityClass
public class MessageConvert {

    public static MessageDTO convert(TextMessage message) {
        try {
            String payload = message.getPayload();
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(payload, MessageDTO.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public static MessageDTO convertToMessageFromString(String message) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(message, MessageDTO.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public static String convertToString(MessageDTO message) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
