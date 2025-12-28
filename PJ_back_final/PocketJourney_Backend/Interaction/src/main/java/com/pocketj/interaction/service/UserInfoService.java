package com.pocketj.interaction.service;

import com.pocketj.interaction.config.ContentRepository;
import com.pocketj.interaction.model.auth.User;
import com.pocketj.interaction.model.content.Content;
import com.pocketj.interaction.model.userinfo.DetailedUserInfo;
import com.pocketj.interaction.model.userinfo.UserInfo;
import com.pocketj.interaction.util.BaseContext;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
public class UserInfoService {
    @Autowired
    private MongoTemplate mongoTemplate;
    @Autowired
    private InterService interService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    public Integer getFollowersCount(String userId) {
        return redisTemplate.opsForSet().size("followers:" + userId).intValue();
    }

    // 获取关注的人数量
    public Integer getFollowingCount(String userId) {
        return redisTemplate.opsForSet().size("following:" + userId).intValue();
    }
    // 获取用户详细信息
    public DetailedUserInfo getDetailedUserInfo(String userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }

        // 从 MongoDB 获取用户信息
        DetailedUserInfo detailedUserInfo = mongoTemplate.findOne(
                new Query(Criteria.where("userId").is(userId)),
                DetailedUserInfo.class
        );
        if (detailedUserInfo == null) {
            log.warn("未找到用户信息, userId: {}", userId);
            return null; // 或者返回一个默认值
        }
        detailedUserInfo.setFansNumber(getFollowersCount(userId));
        detailedUserInfo.setFollowers(getFollowingCount(userId));
        Query query = new Query(Criteria.where("userId").is(userId));
        List<Content> list = mongoTemplate.find(query, Content.class);
        Integer likes=0;
        for(Content content : list) {
            likes+=interService.getLikeCount(content.getContentId());
        }
        detailedUserInfo.setBeLiked(likes);
        log.info("成功从 MongoDB 获取用户信息 {}",detailedUserInfo);
        // 将 UserInfo 转换为 DetailedUserInfo
        return detailedUserInfo;
    }

    public void setDetailedUserInfo(String userid, User user){
        if (user.getNickname() == null){
            user.setNickname("小红薯"+ UUID.randomUUID());
        }
        String avatar=""; //空前端处理默认
        String selfIntro = "做一个独一无二的 Blogger,不仅仅是文字，是灵魂的交响曲!";
        DetailedUserInfo detailedUserInfo = DetailedUserInfo.builder()
                .userId(userid)
                .phone(user.getPhone())
                .nickname(user.getNickname())
                .gender(user.getSex())
                .beLiked(0)
                .avatar(avatar)
                .selfIntro(selfIntro)
                .fansNumber(0)
                .followers(0)
                .build();
        BeanUtils.copyProperties(detailedUserInfo,user);
        mongoTemplate.save(detailedUserInfo);
        log.info("MongoDB成功保存用户信息,{}}",detailedUserInfo);
    }
    // 更新用户名和头像
    public void updateUserNameandAvatar(UserInfo userInfo) {
        if (userInfo == null || userInfo.getUserId() == null) {
            throw new IllegalArgumentException("User info or User ID cannot be null");
        }
        // 检查是否存在该用户
        DetailedUserInfo detailedUserInfo = mongoTemplate.findOne(
                new Query(Criteria.where("userId").is(userInfo.getUserId())),
                DetailedUserInfo.class
        );
        if (detailedUserInfo == null) {
            log.warn("无法更新用户信息, 因为用户不存在, userId: {}", userInfo.getUserId());
            throw new IllegalArgumentException("User does not exist");
        }
        BeanUtils.copyProperties(userInfo,detailedUserInfo);
        mongoTemplate.save(detailedUserInfo);
        log.info("成功更新用户信息{}", detailedUserInfo);
    }
    public UserInfo getUserInfo(String userId) {
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }

//         从 MongoDB 获取用户信息
        DetailedUserInfo detailedUserInfo = mongoTemplate.findOne(
                new Query(Criteria.where("userId").is(userId)),
                DetailedUserInfo.class
        );
        if (detailedUserInfo == null) {
            log.warn("未找到用户信息, userId: {}", userId);
            return null; // 或者返回一个默认值
        }
//
//        log.info("成功从 MongoDB 获取用户信息 {}",detailedUserInfo);
        UserInfo userInfo = new UserInfo();
        BeanUtils.copyProperties(detailedUserInfo,userInfo);
        log.info("返回userinfo:{}",userInfo);
        // 将 UserInfo 转换为 DetailedUserInfo
        return userInfo;
    }
}
