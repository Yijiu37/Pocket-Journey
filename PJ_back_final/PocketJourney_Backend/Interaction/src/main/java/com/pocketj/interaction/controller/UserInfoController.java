package com.pocketj.interaction.controller;

import com.pocketj.interaction.model.userinfo.DetailedUserInfo;
import com.pocketj.interaction.model.userinfo.UserInfo;
import com.pocketj.interaction.service.FollowService;
import com.pocketj.interaction.service.UserInfoService;
import com.pocketj.interaction.util.BaseContext;
import com.pocketj.interaction.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173") // 允许来自前端的跨域请求
@RestController
@Slf4j
@RequestMapping("/userinfo")
public class UserInfoController {
    @Autowired
    private UserInfoService userInfoService;
    @Autowired
    private FollowService followService;
    public UserInfoController(UserInfoService userInfoService) {
        this.userInfoService = userInfoService;
    }
    @GetMapping("/{userId}")
    public Result<DetailedUserInfo> getUserInfo(@PathVariable String userId){
        log.info("查询{}的userinfo",userId);
        DetailedUserInfo info = userInfoService.getDetailedUserInfo(userId);
        info.setFollowed(followService.isFollowing(userId));
        log.info("{}",info);
        return Result.success(info);
    }
//    注册的时候就加进去
    @PostMapping
    public Result updateUserInfo(@RequestBody UserInfo userInfo){
        log.info("更新userinfo:{}",userInfo);
        userInfoService.updateUserNameandAvatar(userInfo);
        DetailedUserInfo info = userInfoService.getDetailedUserInfo(userInfo.getUserId());
        return Result.success(info);
    }

}
