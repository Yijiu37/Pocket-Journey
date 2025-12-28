package com.pocketj.interaction.controller;

import com.pocketj.interaction.model.inter.Followers;
import com.pocketj.interaction.service.FollowService;
import com.pocketj.interaction.util.BaseContext;
import com.pocketj.interaction.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173") // 允许来自前端的跨域请求
@RestController
@Slf4j
@RequestMapping("/follow")
public class FollowController {
    @Autowired
    private FollowService followService;

    // 关注
    @PostMapping("/{userId}")
    public Result follow(@PathVariable String userId) {
        log.info("关注");
        followService.follow(userId, BaseContext.getCurrentId());
        return Result.success("关注成功");
    }
    //取消关注
    @PostMapping("/{userId}/unfollow")
    public Result unfollow(@PathVariable String userId) {
        log.info("取消关注");
        followService.unfollow(userId,BaseContext.getCurrentId());
        return Result.success("取消关注成功");
    }
    //获取关注列表
    @GetMapping("/{userId}")
    public Result<Followers> getFollowing(@PathVariable String userId){
        log.info("获取关注列表");
        return Result.success(followService.getFollowing(userId));
    }
    @GetMapping("/{userId}/fans")
    public Result<Followers> getFollowers(@PathVariable String userId){
        log.info("获取粉丝列表");
        return Result.success(followService.getFollowers(userId));
    }
}
