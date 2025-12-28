package com.pocketj.message.model;

import lombok.Data;

import java.util.List;

@Data
public class ReadReceiptDTO {
    private String toUserId;
    private List<String> messageIds;
    private boolean read;
}
