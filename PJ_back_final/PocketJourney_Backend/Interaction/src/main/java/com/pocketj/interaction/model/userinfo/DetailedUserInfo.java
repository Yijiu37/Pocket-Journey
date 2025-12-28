package com.pocketj.interaction.model.userinfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "DetailedUserInfo")
public class DetailedUserInfo {
    @Id
    private String userId;
    private String nickname;
    private String avatar;
    private String selfIntro;
    private Integer fansNumber;
    private Integer beLiked;
    private Integer followers;
    private String gender;
    private String phone;
    private boolean isFollowed;
}
