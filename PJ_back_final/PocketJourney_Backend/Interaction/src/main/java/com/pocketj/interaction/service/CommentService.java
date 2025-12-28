package com.pocketj.interaction.service;


import com.pocketj.interaction.exception.ArgumentException;
import com.pocketj.interaction.model.comment.Comment;
import com.pocketj.interaction.config.CommentRepository;
import com.pocketj.interaction.model.comment.CommentList;
import com.pocketj.interaction.util.BaseContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 发布一级评论
    public Comment postComment(String userId, String contentId, String content) {
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setUserId(userId);
        comment.setContentId(contentId);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = LocalDateTime.now().format(formatter);
        comment.setTimestamp(formattedDate);
        log.info("插入评论{}",comment);
        return commentRepository.save(comment);
    }

    // 回复评论（二级评论）
    public Comment postReply(String userId, String firstCommentId,String secondCommentId, String content,String repliedToUserId) {
        //回复一级评论时secondCommentId为空，回复二级评论时firstCommentId，secondCommentId都不为空，一共只分两级
        Optional<Comment> parentCommentOpt = commentRepository.findById(firstCommentId);
        if (!parentCommentOpt.isPresent()) {
            throw new ArgumentException("Parent comment not found");
        }
        Comment parentComment = parentCommentOpt.get();
        // 初始化 replies 列表（如果为 null）
        if (parentComment.getReplies() == null) {
            parentComment.setReplies(new ArrayList<>());
        }
        Comment.Reply reply = new Comment.Reply();
        reply.setContent(content);
        reply.setUserId(userId);
        reply.setReplyCommentId(UUID.randomUUID().toString());
//        reply.setFirstCommentId(firstCommentId);
//        如果回复二级评论，记录回复评论的id,方便删除的时候递归删除
        if(secondCommentId!=null){
            reply.setSecondCommentId(secondCommentId);
        }
        // 使用 yyyy-MM-dd 格式设置时间戳
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = LocalDateTime.now().format(formatter);
        reply.setTimestamp(formattedDate);
        reply.setRepliedToUserId(repliedToUserId);
        parentComment.getReplies().add(reply);
        commentRepository.save(parentComment);
        return parentComment;
    }
//    删除评论
    public void deleteComment(String commentId, String contentId,String firstCommentId) {
        log.info("删除评论");
        //判断是否是二级评论，如果是一级评论直接删除，如果是二级评论，删除本评论和回复本评论的评论
        if(commentId.length()==24){//一级评论，firstCommentId为null
            log.info("判断为一级评论");
            // 根据 commentId 查找评论
            Comment comment = commentRepository.findById(commentId).orElse(null);
            if (comment == null) {
                throw new IllegalArgumentException("评论不存在");
            }
            // 验证评论是否属于指定的内容
            if (!comment.getContentId().equals(contentId)) {
                throw new IllegalArgumentException("评论与内容不匹配");
            }
            // 删除评论及其相关的回复
            commentRepository.deleteById(commentId);
            // 日志记录
            log.info("一级评论删除成功：评论ID=" + commentId + "，内容ID=" + contentId);
        }
        else if(commentId.length()==36){//二级评论
            log.info("判断为二级评论");
            Comment comment = commentRepository.findById(firstCommentId).orElse(null);
            if (comment == null) {
                throw new IllegalArgumentException("评论不存在");
            }
            // 验证评论是否属于指定的内容
            if (!comment.getContentId().equals(contentId)) {
                throw new IllegalArgumentException("评论与内容不匹配");
            }
            List<Comment.Reply> replies = comment.getReplies();
            if (replies != null) {
                // 移除所有与该二级评论相关的评论
                replies.removeIf(reply -> {
                    // 删除与目标 commentId 关联的子回复
                    if (reply.getReplyCommentId().equals(commentId) || (reply.getSecondCommentId()!=null&&reply.getSecondCommentId().equals(commentId))) {
                        log.info("删除子评论或子回复：{}" ,reply);
                        return true;
                    }
                    return false;
                });

                // 更新一级评论的回复列表
                comment.setReplies(replies);
                commentRepository.save(comment);
            }

            log.info("二级评论及其关联评论删除成功：评论ID={}",commentId);
        }

    }
    // 获取评论列表
    public CommentList getCommentsByContentId(String contentId) {
        List<Comment> comments = commentRepository.findByContentId(contentId);
        return new CommentList(comments.size(),comments);
    }

}

