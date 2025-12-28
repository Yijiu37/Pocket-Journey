package com.pocketj.interaction.config;


import com.pocketj.interaction.model.comment.Comment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CommentRepository extends MongoRepository<Comment, String> {
    // 根据 contentId 获取评论列表
    List<Comment> findByContentId(String contentId);
}
