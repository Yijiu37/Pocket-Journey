package com.pocketj.message.service.impl;

import com.pocketj.message.dao.MessageRepository;
import com.pocketj.message.model.ChatMessage;
import com.pocketj.message.service.HistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
@Slf4j
@Service
public class HistoryServiceImpl implements HistoryService {
    @Autowired
    private MessageRepository messageRepository;
    @Override
    // 分页拉取聊天记录
    public List<ChatMessage> getHistoryMessages(String userId1, String userId2, int page, int pageSize) {
        return  messageRepository.getChatMessages(userId1,userId2,page,pageSize);
    }
}
