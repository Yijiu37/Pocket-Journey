package com.pocketj.message.model;


import lombok.Data;

@Data
public class UserStatus {
    private String userId;
    private boolean online;
    private long lastOnlineTime;
}
