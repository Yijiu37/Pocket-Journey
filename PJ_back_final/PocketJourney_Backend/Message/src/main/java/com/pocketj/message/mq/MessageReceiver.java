package com.pocketj.message.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pocketj.message.config.NettyChannelManager;
import com.pocketj.message.dao.MessageRepository;
import com.pocketj.message.model.AckMessage;
import com.pocketj.message.model.ChatMessage;
import com.pocketj.message.service.UserStatusService;
import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 从队列中接收消息并推送给用户
 */
@Slf4j
@Component
public class MessageReceiver {
    @Autowired
    private NettyChannelManager channelManager;
    @Autowired
    private RedisTemplate<String,String> redisTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MessageRepository messageRepository;
    @RabbitListener(queues = "#{@chatQueue}")
    public void receiveMessage(String messageJson) {
        try {
            ChatMessage msg = objectMapper.readValue(messageJson, ChatMessage.class);
            String toUserId = msg.getToUserId();
//            if (userStatusService.isOnline(toUserId)) {
            if (channelManager.isOnline(toUserId)) {
                Channel channel = channelManager.getChannel(toUserId);
                if (channel != null && channel.isActive()) {
                    // 在线则直接通过WebSocket发送
                    String processedKey = "processed_message:" + msg.getMessageId(); // 唯一标识
                    if (Boolean.TRUE.equals(redisTemplate.hasKey(processedKey))) {
                        // 如果消息已经处理过，则直接返回，避免重复处理
                        log.info("Message with ID " + msg.getMessageId() + " is already processed. Skipping...");
                        return;
                    }
                    channel.writeAndFlush(new io.netty.handler.codec.http.websocketx.TextWebSocketFrame(objectMapper.writeValueAsString(msg)));
                    // 发送ACK给消息方,在接受离线消息时也要进行ACK,这里我简化为只要服务器存为历史记录或者发到对方都发送ACK
                    Channel fromChannel = channelManager.getChannel(msg.getFromUserId());
                    AckMessage ackMessage = AckMessage.builder()
                            .messageId(msg.getMessageId())
                            .archived(true)
                            .build();
                    fromChannel.writeAndFlush(new io.netty.handler.codec.http.websocketx.TextWebSocketFrame(objectMapper.writeValueAsString(ackMessage)));
                }
                else {
                    // 用户在线但 Channel 不活跃，存储离线消息
                    log.warn("用户 {} 在线，但 Channel 不活跃，存储为离线消息", toUserId);
//                    messageRepository.saveOfflineMessage(toUserId, msg);
                    messageRepository.saveChatMessage(msg);
                }
            } else {
                // 用户不在线，存储离线消息
                log.info("用户 {} 不在线，存储为离线消息", toUserId);
//                messageRepository.saveOfflineMessage(toUserId, msg);
                messageRepository.saveChatMessage(msg);
                Channel fromChannel = channelManager.getChannel(msg.getFromUserId());
                AckMessage ackMessage = AckMessage.builder()
                        .messageId(msg.getMessageId())
                        .archived(true)
                        .build();
                fromChannel.writeAndFlush(new io.netty.handler.codec.http.websocketx.TextWebSocketFrame(objectMapper.writeValueAsString(ackMessage)));
            }
        } catch (Exception e) {
            log.error("处理 MQ 消息时出错: {}", e.getMessage());
        }
    }

//    @RabbitListener(queues = "#{@chatQueue}")
//    public void receiveReadReceipt(String messageJson){
//
//    }
//    @RabbitListener(queues = "#{@chatQueue}")
//    public void receiveAckMessage(String messageJson){
//        try {
//            AckMessage msg = objectMapper.readValue(messageJson, AckMessage.class);
//
//        } catch (Exception e) {
//            log.error("处理 MQ 消息时出错: {}", e.getMessage());
//        }
//    }
}
