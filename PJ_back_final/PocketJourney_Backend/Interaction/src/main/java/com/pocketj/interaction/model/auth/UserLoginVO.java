package com.pocketj.interaction.model.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginVO implements Serializable {

    private String userid;

    private String nickname;

    private String avatar;

    private String token;

    private String gender;

    private String phone;
}
