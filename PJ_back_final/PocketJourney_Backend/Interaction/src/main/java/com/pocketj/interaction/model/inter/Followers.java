package com.pocketj.interaction.model.inter;

import com.pocketj.interaction.model.userinfo.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class Followers {
    private Integer total;
    private List<UserInfo> followers;
}
