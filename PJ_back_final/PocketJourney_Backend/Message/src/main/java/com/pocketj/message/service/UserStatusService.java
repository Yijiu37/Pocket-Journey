package com.pocketj.message.service;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
public interface UserStatusService {
    void setUserOnline(String userId);
    void setUserOffline(String userId);
    boolean isOnline(String userId);
}
