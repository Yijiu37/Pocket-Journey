package com.pocketj.message.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.pocketj.message.model.Friend;

import java.util.List;

public interface FriendService {
    void insertFriend(String userId,Friend friend) throws JsonProcessingException;
    List<Friend> getFriendList(String userId,int page,int pageSize);

}
