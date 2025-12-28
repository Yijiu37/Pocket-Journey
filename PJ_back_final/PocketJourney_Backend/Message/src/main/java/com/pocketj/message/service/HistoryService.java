package com.pocketj.message.service;

import com.pocketj.message.model.ChatMessage;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public interface HistoryService {
    List<ChatMessage> getHistoryMessages(String userId, String withUserId, int page, int size);
}
