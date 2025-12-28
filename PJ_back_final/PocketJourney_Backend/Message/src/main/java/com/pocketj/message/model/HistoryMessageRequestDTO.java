package com.pocketj.message.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HistoryMessageRequestDTO {
    private String withUserId; // 与谁的聊天记录
    private int page = 0;      // 页码，默认0
    private int size = 20;     // 每页数量，默认20
}