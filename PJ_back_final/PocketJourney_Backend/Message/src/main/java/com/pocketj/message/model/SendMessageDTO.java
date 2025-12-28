package com.pocketj.message.model;

import lombok.Data;

@Data
public class SendMessageDTO {
    private String toUserId;
    private String content;
    private String fromUserId;
}
