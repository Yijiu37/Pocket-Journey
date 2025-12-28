package com.pocketj.interaction.service;

import com.pocketj.interaction.model.inter.Followers;
import com.pocketj.interaction.model.userinfo.User;
import com.pocketj.interaction.model.userinfo.UserInfo;
import com.pocketj.interaction.util.BaseContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class FollowService {
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private UserInfoService userInfoService;

    // 关注操作：博主的粉丝加一个，粉丝的关注加一个
    public void follow(String userId, String followerId) {
        // 用户A关注用户B
        redisTemplate.opsForSet().add("followers:" + userId, followerId);  // 用户A的关注者列表加上用户B
        redisTemplate.opsForSet().add("following:" + followerId, userId);  // 用户B的关注列表加上用户A
    }

    // 取消关注操作：博主的粉丝减一个，粉丝的关注减一个
    public void unfollow(String userId, String followerId) {
        // 用户A取消关注用户B
        redisTemplate.opsForSet().remove("followers:" + userId, followerId);  // 用户A的关注者列表移除用户B
        redisTemplate.opsForSet().remove("following:" + followerId, userId);  // 用户B的关注列表移除用户A
    }

    // 获取粉丝数量
    public Integer getFollowersCount(String userId) {
        return redisTemplate.opsForSet().size("followers:" + userId).intValue();
    }

    // 获取关注的人数量
    public Integer getFollowingCount(String userId) {
        return redisTemplate.opsForSet().size("following:" + userId).intValue();
    }
    // 获取粉丝列表及详情
    public Followers getFollowers(String userId) {
        Set<String> followerIds = redisTemplate.opsForSet().members("followers:" + userId);
        List<UserInfo> finalFollowers = new ArrayList<>();
        for (String followerId : followerIds) {
            UserInfo userInfo = userInfoService.getUserInfo(followerId);
            userInfo.setFollowed(isFollowing(followerId));
            finalFollowers.add(userInfo);
        }
        log.info("获取粉丝列表：{}", finalFollowers);
        return new Followers(finalFollowers.size(),finalFollowers);
    }
    // 获取粉丝列表及详情
    public Followers getFollowing(String userId) {
        Set<String> followerIds = redisTemplate.opsForSet().members("following:" + userId);
        List<UserInfo> finalFollowers = new ArrayList<>();
        for (String followerId : followerIds) {
            UserInfo userInfo = userInfoService.getUserInfo(followerId);
            userInfo.setFollowed(isFollowing(followerId));
            finalFollowers.add(userInfo);
        }
        log.info("获取关注列表：{}", finalFollowers);
        return new Followers(finalFollowers.size(),finalFollowers);
    }

    // 判断是否关注
    public boolean isFollowing(String followerId) {
        String userId = BaseContext.getCurrentId();
        return redisTemplate.opsForSet().isMember("following:" + userId, followerId);
    }

}

//package com.pocketj.interaction.service;
//
//import com.pocketj.interaction.config.NeoRepository;
//import com.pocketj.interaction.model.inter.Followers;
//import com.pocketj.interaction.model.userinfo.User;
//import com.pocketj.interaction.model.userinfo.UserInfo;
//import com.pocketj.interaction.util.BaseContext;
//import org.neo4j.driver.Session;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.stereotype.Service;
//
//import org.neo4j.driver.Driver;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//@Service
//public class FollowService {
//    @Autowired
//    private NeoRepository neoRepository;
//    //TODO 博主的粉丝加一个,粉丝的关注加一个
//    // 关注操作：博主的粉丝加一个，粉丝的关注加一个
//    // 关注
//    public void follow(String userId, String followerId) {
//        neoRepository.follow(userId, followerId);
//    }
//    // 取消关注
//    public void unfollow(String userId, String followerId) {
//        neoRepository.unfollow(userId, followerId);
//    }
//
//    // 获取粉丝数量
//    public Integer getFollowersCount(String userId) {
//        return neoRepository.countFollowers(userId);
//    }
//    // 获取关注的人数量
//    public Integer getFollowingCount(String userId) {
//        return neoRepository.countFollowing(userId);
//    }
//    // 获取粉丝列表及详情
//    public Followers getFollowers(String userId) {
//        List<User> followers = neoRepository.findFollowers(userId);
//        List<UserInfo> finalFollowers = new ArrayList<>();
//        for(User u:followers){
//            finalFollowers.add(UserInfo.builder().userId(u.getUserId()).avatar(u.getAvatar()).nickname(u.getNickName()).selfIntro(u.getSelfIntro()).isFollowed(isFollowing(u.getUserId())).build());
//        }
//        return new Followers(finalFollowers.size(),finalFollowers);
//    }
//    public boolean isFollowing(String followerId) {
//        String userId = BaseContext.getCurrentId();
//        return neoRepository.isFollowing(userId, followerId);
//    }
//
//
//}
