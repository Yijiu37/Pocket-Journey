package com.pocketj.interaction.model.content;

import com.pocketj.interaction.model.userinfo.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContentWithInfo implements Serializable {
    private String title;
    private String contentId;
    private String userId;
    private UserInfo userInfo;
    private String firstPhoto;
    private String status;
    private Integer like;
    private boolean isLiked;
}
