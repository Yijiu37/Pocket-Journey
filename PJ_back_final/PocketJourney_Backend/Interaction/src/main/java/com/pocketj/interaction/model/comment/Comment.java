package com.pocketj.interaction.model.comment;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * 评论模型
 */
@Data
@Document(collection = "comments")
public class Comment {

    @Id
    private String commentId;
    private String content;  // 评论内容
    private String userId;   // 评论者的用户ID
    private String timestamp;   // 评论时间
    private String contentId; // 对应博客的 contentId
    private List<Reply> replies; // 回复（针对二级评论）

    @Data
    public static class Reply {
        private String replyCommentId;
        private String secondCommentId;//回复主评论为空，回复二级评论时记录
        private String content;         // 回复内容
        private String userId;          // 回复者ID
        private String timestamp;         // 回复时间
        private String repliedToUserId; // 被回复的用户ID
    }
}

