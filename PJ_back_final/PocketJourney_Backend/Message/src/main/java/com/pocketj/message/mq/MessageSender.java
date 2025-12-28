package com.pocketj.message.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pocketj.message.model.AckMessage;
import com.pocketj.message.model.ChatMessage;
import com.pocketj.message.model.ReadReceiptDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MessageSender {

    @Value("${message.exchange.name:chat_exchange}")
    private String exchangeName;

    @Value("${message.routing.key:chat_message}")
    private String routingKey;

    @Autowired
    private AmqpTemplate amqpTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void sendMessage(ChatMessage msg) {
        try {
            String json = objectMapper.writeValueAsString(msg);
            amqpTemplate.convertAndSend(exchangeName, routingKey, json);
            log.info("MessageSender: 发送消息到 MQ: {}", json);
        } catch (Exception e) {
            // handle error
            log.error("发送消息到 MQ 时出错: {}", e.getMessage());
        }
    }

}
