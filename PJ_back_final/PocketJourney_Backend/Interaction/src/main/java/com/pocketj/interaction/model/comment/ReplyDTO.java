package com.pocketj.interaction.model.comment;

import lombok.Data;

@Data
public class ReplyDTO {
    private String firstCommentId;
    private String secondCommentId;
    private String content;
    private String repliedToUserId;
}
