//package com.pocketj.message.service.impl;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.pocketj.message.config.NettyChannelManager;
//import com.pocketj.message.dao.MessageRepository;
//import com.pocketj.message.model.ChatMessage;
//import com.pocketj.message.model.MessageDTO;
//import com.pocketj.message.mq.MessageSender;
//import com.pocketj.message.service.MessageService;
//import com.pocketj.message.util.MessageUtil;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class MessageServiceImpl implements MessageService {
//    @Autowired
//    private MessageRepository messageRepository;
//    @Autowired
//    private NettyChannelManager channelManager;
//    @Autowired
//    private MessageSender messageSender;

//    @Override
//    public List<ChatMessage> pullOfflineMessages(String userId) {
//        List<ChatMessage> offlineMsgs = messageRepository.getOfflineMessages(userId);
//        if (!offlineMsgs.isEmpty()) {
//            // 拉取后清空离线列表，假设拉取即清除
//            messageRepository.clearOfflineMessages(userId);
//        }
//        return offlineMsgs;
//    }

//    @Override
//    public void handleIncomingMessage(ChatMessage msg) {
//        // 这里处理接收到的消息，比如存入RabbitMQ
//        messageRepository.saveChatMessage(msg);
//        messageSender.sendMessage(msg);
//    }

//}
