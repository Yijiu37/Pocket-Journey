package com.pocketj.message.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Friend {
    private String friendId;
    private String nickname;
    private String friendAvatar;
    private String lastMessage;
}
