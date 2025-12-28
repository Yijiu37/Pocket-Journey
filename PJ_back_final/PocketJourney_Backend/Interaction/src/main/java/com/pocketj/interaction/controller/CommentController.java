package com.pocketj.interaction.controller;


import com.pocketj.interaction.model.comment.*;
import com.pocketj.interaction.service.CommentService;
import com.pocketj.interaction.util.BaseContext;
import com.pocketj.interaction.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173") // 允许来自前端的跨域请求
@RestController
@RequestMapping("/comments")
@Slf4j
public class CommentController {

    @Autowired
    private CommentService commentService;

    // 发布一级评论
    @PostMapping("/{contentId}")
    public Result<Comment> postComment(@PathVariable String contentId,
                                       @RequestBody CommentDTO commentDTO) {
        String content=commentDTO.getContent();
        log.info("发表一级评论：{},{},{}",BaseContext.getCurrentId(),contentId,content);
        Comment comment = commentService.postComment(BaseContext.getCurrentId(), contentId, content);
//        commentService.increaseCommentCount(contentId);
        return Result.success(comment);
    }

    // 回复二级评论
    @PostMapping("/{contentId}/reply")
    public Result<Comment> postReply(@RequestBody ReplyDTO replyDTO) {
        String content=replyDTO.getContent();
        log.info("发表二级评论：{},{}",BaseContext.getCurrentId(),replyDTO);
        Comment comment = commentService.postReply(BaseContext.getCurrentId(), replyDTO.getFirstCommentId(), replyDTO.getSecondCommentId(),content,replyDTO.getRepliedToUserId());
        return Result.success(comment);
    }

    // 获取评论列表
    @GetMapping("/{contentId}")
    public Result<CommentList> getComments(@PathVariable String contentId) {
        CommentList comments=commentService.getCommentsByContentId(contentId);
        return Result.success(comments);
    }

    // 删除评论
    @DeleteMapping("/{contentId}/delete")
    public Result<String> deleteComment(@PathVariable String contentId, @RequestBody DeleteCommentDTO deleteCommentDTO) {
        log.info("删除评论");
        commentService.deleteComment(deleteCommentDTO.getCommentId(), contentId,deleteCommentDTO.getFirstCommentId());
        return Result.success("Comment deleted successfully");
    }

}