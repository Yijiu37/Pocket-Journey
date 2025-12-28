package com.pocketj.message.dao;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pocketj.message.model.ChatMessage;
import com.pocketj.message.model.Friend;
import com.pocketj.message.model.MessageDTO;
import com.pocketj.message.util.Util;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Repository
@Slf4j
public class MessageRepository {
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private ObjectMapper objectMapper;


    public void markMessageAsRead(String userId1, String userId2, List<String> messageIds) {
        try {
            // 生成 Redis 键
            String chatKey = Util.generateChatKey(userId1, userId2);

            // 从 Redis 获取所有消息
            List<String> messageJsonList = redisTemplate.opsForList().range(chatKey, 0, -1);

            if (messageJsonList != null && !messageJsonList.isEmpty()) {
                // 创建一个 Set 以加速查找目标消息 ID
                Set<String> messageIdSet = new HashSet<>(messageIds);

                for (int i = 0; i < messageJsonList.size(); i++) {
                    String messageJson = messageJsonList.get(i);
                    MessageDTO message = objectMapper.readValue(messageJson, MessageDTO.class);

                    if (messageIdSet.contains(message.getMessageId())) {
                        // 如果找到目标消息，将其标记为已读
                        message.setRead(true);

                        // 将更新后的消息转换为 JSON
                        String updatedMessageJson = objectMapper.writeValueAsString(message);

                        // 更新 Redis 中的消息
                        redisTemplate.opsForList().set(chatKey, i, updatedMessageJson);

                        log.info("消息 {} 已被标记为已读", message.getMessageId());
                    }
                }
                log.info("成功标记消息为已读: {}", messageIds);
            } else {
                log.warn("未找到聊天记录，Redis key: {}", chatKey);
            }
        } catch (Exception e) {
            log.error("标记消息为已读时出错: {}", e.getMessage(), e);
        }
    }


    private String generateFriendKey(String userId){
        return "UserId:"+userId+"Friends:";
    }
    public void insertFriend(String userId, Friend friend){
        try {
            String key = generateFriendKey(userId);
            String friendJson = objectMapper.writeValueAsString(friend);
            redisTemplate.opsForList().rightPush(key,friendJson);
        }
        catch (Exception e){
            log.error(e.getMessage());
        }
    }
    public List<Friend> getFriendList(String userId,int page, int pageSize){
        try {
            String key = generateFriendKey(userId);
            int start = (page - 1) * pageSize;
            int end = start + pageSize - 1;
            List<String> friendJsonList = redisTemplate.opsForList().range(key,start,end);
            List<Friend> friendList = new ArrayList<>();
            if(friendJsonList!=null){
                for (String f:friendJsonList){
                    Friend friend = objectMapper.readValue(f, Friend.class);
                    friendList.add(friend);
                }
            }
            return friendList;
        }
        catch (Exception e){
            log.error(e.getMessage());
        }
        return null;
    }
    // 保存聊天记录到 Redis
    public void saveChatMessage(ChatMessage msg) {
        try {
            // 构造聊天消息对象
            MessageDTO message =MessageDTO.builder()
                    .messageId(msg.getMessageId())
                    .fromUserId(msg.getFromUserId())
                    .toUserId(msg.getToUserId())
                    .content(msg.getContent())
                    .timestamp(msg.getTimestamp())
                    .isPersisted(false)
                    .chatKey(Util.generateChatKey(msg.getFromUserId(), msg.getToUserId()))
                    .build();
            // 转换为 JSON 格式
            String messageJson = objectMapper.writeValueAsString(message);
            // 存储到 Redis 的 List
            String chatKey = message.getChatKey();
            redisTemplate.opsForList().rightPush(chatKey, messageJson);
            // 可选：设置 Redis 键过期时间（7 天）
            redisTemplate.expire(chatKey, 7, TimeUnit.DAYS);
            log.info("redis存储消息:key={},value={}",chatKey, messageJson);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }
    public List<ChatMessage> getChatMessages(String userId1, String userId2, int page, int pageSize) {
        try {
            // 生成 Redis 键
            String chatKey = Util.generateChatKey(userId1, userId2);
            // 计算分页范围
            int start = (page - 1) * pageSize;
            int end = start + pageSize - 1;
            // 从 Redis 获取数据
            List<String> messageJsonList = redisTemplate.opsForList().range(chatKey, start, end);
            // 将 JSON 转换为消息对象
            List<ChatMessage> messages = new ArrayList<>();
            if (messageJsonList != null) {
                for (String messageJson : messageJsonList) {
                    MessageDTO message = objectMapper.readValue(messageJson, MessageDTO.class);
                    ChatMessage chatMessage = new ChatMessage();
                    chatMessage.setToUserId(message.getToUserId());
                    chatMessage.setTimestamp(message.getTimestamp());
                    chatMessage.setContent(message.getContent());
                    chatMessage.setRead(message.isRead());
                    chatMessage.setMessageId(message.getMessageId());
                    chatMessage.setFromUserId(message.getFromUserId());
                    messages.add(chatMessage);
                }
            }
            return messages;
        } catch (Exception e) {
            log.error(e.getMessage());
            return new ArrayList<>();
        }
    }

}

