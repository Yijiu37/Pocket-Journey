package com.pocketj.interaction.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Util {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static String getCurrentTimestamp(){
        return LocalDateTime.now().format(formatter);
    }
    public static String generateMessageId(){
        return UUID.randomUUID().toString();
    }
    // 生成 Redis 键名
    public static String generateChatKey(String userId1, String userId2) {
        if (userId1.compareTo(userId2) < 0) {
            return "chat:" + userId1 + ":" + userId2;
        } else {
            return "chat:" + userId2 + ":" + userId1;
        }
    }
}
