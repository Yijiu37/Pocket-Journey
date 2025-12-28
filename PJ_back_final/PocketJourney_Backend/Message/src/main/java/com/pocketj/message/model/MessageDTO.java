package com.pocketj.message.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MessageDTO {
    private String messageId;
    private String fromUserId;
    private String toUserId;
    private String content;
    private String timestamp;
    private boolean isPersisted;
    private String chatKey;
    private boolean read;
}
