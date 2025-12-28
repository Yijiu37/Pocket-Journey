package com.pocketj.interaction.model.comment;

import lombok.Data;

@Data
public class DeleteCommentDTO {
    private String commentId;
//    private String contentId;
    private String firstCommentId;//一级评论为null,二级评论为一级评论id
}
