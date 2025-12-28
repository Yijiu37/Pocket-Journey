package com.pocketj.interaction.service;

import com.pocketj.interaction.config.ContentRepository;
import com.pocketj.interaction.model.content.Content;
import com.pocketj.interaction.model.content.ContentList;
import com.pocketj.interaction.model.content.ContentWithInfo;
import com.pocketj.interaction.model.userinfo.DetailedUserInfo;
import com.pocketj.interaction.model.userinfo.UserInfo;
import com.pocketj.interaction.util.BaseContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
@Service
@Slf4j
public class InterService {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ContentRepository contentRepository;

    @Autowired
    private MongoTemplate mongoTemplate;
    // 浏览
    public void viewContent(String contentId) {
        String key = "content:" + contentId + ":view";
        redisTemplate.opsForValue().increment(key, 1);
    }
    //获得浏览次数
    public Integer getViewCount(String contentId) {
        String key = "content:" + contentId + ":view";
        return (Integer) redisTemplate.opsForValue().get(key);
    }
    // 获取点赞数
    public Integer getLikeCount(String contentId) {
//        String key = "content:" + contentId + ":likes";
//        Integer c = (Integer) redisTemplate.opsForValue().get(key);
        String pattern = "content:" + contentId + ":likes*"; // 匹配包含指定模式的键
        Integer count = 0;

        // 使用 scan 命令扫描匹配的键
        Cursor<byte[]> cursor = redisTemplate.getConnectionFactory().getConnection()
                .scan(ScanOptions.scanOptions().match(pattern).build());

        // 遍历匹配到的所有键，统计数量
        while (cursor.hasNext()) {
            cursor.next();
            count++;
        }

        return count; // 返回匹配键的数量
    }
    public boolean isLike(String contentId) {
        String key = "content:" + contentId + ":likes"+BaseContext.getCurrentId();
        Integer count = (Integer) redisTemplate.opsForValue().get(key);
        return count != null && count > 0;
    }
    // 收藏
    public void likeContent(String contentId) {
        String key = "content:" + contentId + ":likes"+BaseContext.getCurrentId();
        redisTemplate.opsForValue().increment(key, 1);
        log.info("点赞次数增加成功");
        // 用户收藏夹的 key
        String userId= BaseContext.getCurrentId();
        String userCollectKey = "user:" + userId + ":likes";
        // 将 contentId 添加到用户收藏夹
        redisTemplate.opsForSet().add(userCollectKey, contentId);
        log.info("用户 [{}] 点赞内容 [{}] 收藏成功", userId, contentId);
    }
    // 取消收藏
    public void unLikeContent(String contentId) {
        String key = "content:" + contentId + ":likes"+BaseContext.getCurrentId();
        redisTemplate.delete(key);
        log.info("收藏次数减少成功");
        String userId=BaseContext.getCurrentId();
        String userCollectKey = "user:" + userId + ":likes";
        // 从用户收藏夹移除 contentId
        redisTemplate.opsForSet().remove(userCollectKey, contentId);
        log.info("用户 [{}] 取消点赞内容 [{}] 取消收藏成功", userId, contentId);
    }

    //获取所有的收藏的ContentWithInfo,按照时间排序
    public ContentList getUserLikedByTime(String userId) {
        String userCollectKey = "user:" + userId + ":likes";
        // 根据时间顺序获取收藏内容contentId List
        // 根据时间顺序获取收藏内容的 contentId 列表
        Set<Object> idSet = redisTemplate.opsForSet().members(userCollectKey);
        log.info("用户收藏夹：{}",idSet.toString());
        // 将 Set<Object> 转为 List<String>
        List<String> idList = new ArrayList<>();
        if (idSet != null) {
            idList = idSet.stream()
                    .map(Object::toString)
                    .toList();
        }
        log.info("用户收藏夹：{}",idList.toString());
        //通过所有的contentId获取contentwithinfo List
        List<ContentWithInfo> ConList=new ArrayList<>();
        for(String id:idList){
            ConList.add(getContentWithInfo(id));
        }
        return new ContentList((long)ConList.size(),ConList);
    }

    public ContentWithInfo getContentWithInfo(String contentId) {
        // 如果 Redis 中不存在，尝试从数据库加载
        Content content = contentRepository.findById(contentId).orElse(null);
        if (content == null) {
            // 数据库中也不存在，返回 null 或抛出异常
            throw new IllegalArgumentException("Content not found for ID: " + contentId);
        }
        // 构建 ContentWithInfo 对象
//        log.info("查询到content{}",content);
        ContentWithInfo contentWithInfo = new ContentWithInfo();
        BeanUtils.copyProperties(content,contentWithInfo);
        contentWithInfo.setUserInfo(getUserInfo(contentWithInfo.getUserId()));
        contentWithInfo.setLike(getLikeCount(contentWithInfo.getContentId()));
        contentWithInfo.setLiked(isLike(contentWithInfo.getContentId()));
        // 设置第一张图片的 URL（如果有媒体链接）
        if (content.getMediaUrls() != null && !content.getMediaUrls().isEmpty()) {
            contentWithInfo.setFirstPhoto(content.getMediaUrls().get(0));
        } else {
            contentWithInfo.setFirstPhoto(null);
        }
//        log.info("contentWithInfo:{}",contentWithInfo);
        return contentWithInfo;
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
//        log.info("返回userinfo:{}",userInfo);
        // 将 UserInfo 转换为 DetailedUserInfo
        return userInfo;
    }
}
