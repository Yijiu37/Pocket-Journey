package com.pocketj.message.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.pocketj.message.model.ChatMessage;
import com.pocketj.message.model.Friend;
import com.pocketj.message.model.HistoryMessageRequestDTO;
import com.pocketj.message.model.MessageListDTO;
import com.pocketj.message.service.FriendService;
import com.pocketj.message.service.HistoryService;
import com.pocketj.message.util.BaseContext;
import com.pocketj.message.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@Slf4j
@RestController
@RequestMapping("/message")
public class MessageController {
    @Autowired
    private HistoryService historyService;
    @Autowired
    private FriendService friendService;
    /**
     * 拉取离线消息
     */
    @GetMapping("/history/{withUserId}")
    public Result<List<ChatMessage>> getHistoryMessages(@PathVariable  String withUserId) {
        log.info("收到历史消息请求");
        String userId = BaseContext.getCurrentId();
        List<ChatMessage> historyMessages = historyService.getHistoryMessages(userId, withUserId, 1, 100);
        log.info("返回:{}",historyMessages);
        return Result.success(historyMessages);
    }
    @GetMapping("/list/{userId}")
    public Result<List<Friend>> getMessageList(@PathVariable String userId){
        MessageListDTO messageListDTO = new MessageListDTO(1,100);
        log.info("收到来自{}的获取好友列表:{}",userId,messageListDTO);
        List<Friend> friendList = friendService.getFriendList(userId,messageListDTO.getPage(),messageListDTO.getPageSize());
        return Result.success(friendList);
    }

    @PostMapping("/add")
    public Result addMessageFriend(@RequestBody Friend friend) throws JsonProcessingException {
        log.info("收到来自{}的添加好友列表请求:{}",BaseContext.getCurrentId(),friend);
        String userId = BaseContext.getCurrentId();
        friendService.insertFriend(userId,friend);
        return Result.success();
    }
}
