package com.pocketj.message.service.impl;

import com.pocketj.message.service.UserStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class UserStatusServiceImpl implements UserStatusService {
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public void setUserOnline(String userId) {
        redisTemplate.opsForValue().set("user:online:" + userId, "true");
    }

    @Override
    public void setUserOffline(String userId) {
        redisTemplate.delete("user:online:" + userId);
    }

    @Override
    public boolean isOnline(String userId) {
        return "true".equals(redisTemplate.opsForValue().get("user:online:" + userId));
    }
}
