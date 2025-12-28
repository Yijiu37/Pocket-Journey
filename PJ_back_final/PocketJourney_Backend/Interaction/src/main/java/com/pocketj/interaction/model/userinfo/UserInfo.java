package com.pocketj.interaction.model.userinfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserInfo {
    private String userId;
    private String nickname;
    private String avatar;
    private String selfIntro;
    private String phone;
    private boolean isFollowed;
}
