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
public class UserRegisterDTO implements Serializable {


    private String nickname = null;

    private String password = null;


    private String phone = null;

    private String gender = null;


}
