package com.pocketj.interaction.controller;

import com.pocketj.interaction.model.content.ContentList;
import com.pocketj.interaction.service.InterService;
import com.pocketj.interaction.util.BaseContext;
import com.pocketj.interaction.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173") // 允许来自前端的跨域请求
@RestController
@RequestMapping("/inter")
@Slf4j
public class InterController {
    @Autowired
    private InterService interService;
    // 点赞文章
    @PostMapping("/{contentId}/like")
    public Result<Integer> likeContent(@PathVariable String contentId) {
        interService.likeContent(contentId);
        Integer count=interService.getLikeCount(contentId);
        return Result.success(count);
    }
    // 取消点赞文章
    @PostMapping("/{contentId}/dislike")
    public Result<Integer> unlikeContent(@PathVariable String contentId) {
        interService.unLikeContent(contentId);
        Integer count=interService.getLikeCount(contentId);
        return Result.success(count);
    }
    //TODO
    @GetMapping("/getLikedContentList")
    public Result<ContentList> getUserLikedByTime(){
        log.info("获取用户{}点赞过的博客",BaseContext.getCurrentId());
        try{
            ContentList contentList = interService.getUserLikedByTime(BaseContext.getCurrentId());
            return Result.success(contentList);
        }
        catch (Exception e){
            e.printStackTrace();
        }
        return Result.success(null);
    }
}
