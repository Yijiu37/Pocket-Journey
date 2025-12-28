package com.pocketj.message.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pocketj.message.dao.MessageRepository;
import com.pocketj.message.model.Friend;
import com.pocketj.message.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class FriendServiceImpl implements FriendService {
    @Autowired
    private MessageRepository messageRepository;
    @Override
    public void insertFriend(String userId,Friend friend) {
        messageRepository.insertFriend(userId,friend);
    }

    @Override
    public List<Friend> getFriendList(String userId,int page,int pageSize) {
        return messageRepository.getFriendList(userId,page,pageSize);
    }
}
