package com.pocketj.interaction.controller;

import com.pocketj.interaction.model.comment.CommentList;
import com.pocketj.interaction.model.content.*;
import com.pocketj.interaction.model.inter.LikeView;
import com.pocketj.interaction.service.CommentService;
import com.pocketj.interaction.service.ContentService;
import com.pocketj.interaction.service.FollowService;
import com.pocketj.interaction.service.InterService;
import com.pocketj.interaction.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173") // 允许来自前端的跨域请求
@Slf4j
@RestController
@RequestMapping("/content")
public class ContentController {

    @Autowired
    private ContentService contentService;
    @Autowired
    private InterService interService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private FollowService followService;

    @PostMapping("/create")
    public Result<String> createContent(@RequestBody ContentDTO contentDTO) {
//        log.info("Controller:当前线程id" + Thread.currentThread().getId());
        System.out.println("Controller:当前线程id" + Thread.currentThread().getId());
        String userId = BaseContext.getCurrentId();
        log.info("UserId:{},DTO:{}",userId,contentDTO);
        String contentId;
        if(contentDTO.getContentId()==null){
            contentId = contentService.createContent(userId, contentDTO);
        }
        else{
            contentId = contentService.updateContent(userId, contentDTO);
        }

        return Result.success(contentId);
    }
    @PostMapping("/userprofile")
//    @ApiOperation("个人档案分页查询博客")
    public Result<ContentList> userprofile(@RequestBody PageQueryDTO pageQueryDTO) {
        log.info("个人档案分页查询博客，从JWT中解析id，参数为{}",pageQueryDTO);
        log.info("用户id为JWT:{}",BaseContext.getCurrentId());
        ContentList contentList =contentService.getContentlist(BaseContext.getCurrentId(),pageQueryDTO);
        return Result.success(contentList);
    }
    @PostMapping("/pagequerybyuser")
    public Result<ContentList> pagequerybyuser(@RequestBody PageQueryDTO pageQueryDTO) {
        log.info("按照userId分页查询博客，从JWT中解析id，参数为{}",pageQueryDTO);
        log.info("查询用户id为:{}",pageQueryDTO.getUserId());
        ContentList contentList =contentService.getContentlist(pageQueryDTO.getUserId(),pageQueryDTO);
        return Result.success(contentList);
    }
    @PostMapping("/find")
    public Result<ContentList> find(@RequestBody PageQueryDTO pageQueryDTO) {
        log.info("按照userId分页查询博客，从JWT中解析id，参数为{}",pageQueryDTO);
        log.info("查询用户id为:{}",pageQueryDTO.getUserId());
        ContentList contentList =contentService.findContentList(pageQueryDTO);
        return Result.success(contentList);
    }

    @GetMapping("/{contentId}")
    public Result<DetailedContent> retureDetailedContent(@PathVariable String contentId){
        interService.viewContent(contentId);
        Content content=contentService.returnBlog(contentId);
        Integer like =interService.getLikeCount(contentId);
        Integer view= interService.getViewCount(contentId);
        LikeView likeView =new LikeView(like,view);
        CommentList commentList = commentService.getCommentsByContentId(contentId);
        return Result.success(new DetailedContent(content,likeView,commentList));
    }
}

