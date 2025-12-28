package com.pocketj.interaction.service;


import com.pocketj.interaction.config.ContentRepository;
import com.pocketj.interaction.exception.*;
import com.pocketj.interaction.model.content.*;
import com.pocketj.interaction.util.Util;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;


import java.util.*;

@Slf4j
@Service
public class ContentService {
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private ContentRepository contentRepository;

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private InterService interService;

    public String createContent(String userId, ContentDTO request) {
//        log.info("Service:当前线程id{}", Thread.currentThread().getId());

        Content content = Content.builder()
                .contentId(userId + UUID.randomUUID())
                .title(request.getTitle())
                .body(request.getBody())
                .mediaUrls(request.getMediaUrls())
                .visibility(request.getVisibility())
                .status(request.getStatus())
                .tags(request.getTags())
                .createdAt(Util.getCurrentTimestamp())
                .updatedAt(Util.getCurrentTimestamp())
                .userId(userId)
                .build();
        contentRepository.save(content);
        log.info("保存成功：{}",content);
        return content.getContentId();
    }
    public ContentList search(String query) {
        // Check if the query is not empty
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Search query cannot be empty");
        }
        log.info("query={}",query);
        // Trim the query to prevent unnecessary spaces
        query = query.trim();

        // Build a MongoDB query that performs a case-insensitive search on title, tags, and content
        Query searchQuery = new Query();

        // Create a case-insensitive regex pattern
//        String regexPattern = "(?i).*" + query + ".*";  // (?i) for case-insensitive
        String regexPattern = ".*" + query + ".*";  // (?i) for case-insensitive
        regexPattern=regexPattern.trim();
        // Add criteria for fuzzy search on title, tags, and content
        searchQuery.addCriteria(Criteria.where("body").regex(regexPattern));
        List<Content> contentList1 = mongoTemplate.find(searchQuery, Content.class);
        searchQuery.addCriteria(Criteria.where("title").regex(regexPattern));
        List<Content> contentList2 = mongoTemplate.find(searchQuery, Content.class);
//        searchQuery.addCriteria(Criteria.where("body").regex(regexPattern));
        searchQuery.addCriteria(Criteria.where("tags").regex(regexPattern));
        List<Content> contentList3 = mongoTemplate.find(searchQuery, Content.class);
        log.info("Regex Pattern: {}", regexPattern);  // 输出构建的正则表达式
        log.info("Search query: {}", searchQuery);  // 输出构建的查询对象

        // Execute the search query on MongoDB
//        List<Content> contentList = mongoTemplate.find(searchQuery, Content.class);
//        log.info("contentList={}",contentList);
        // Convert the list of Content to ContentWithInfo
        List<ContentWithInfo> finalContentList = new ArrayList<>();
        Set<ContentWithInfo> uniqueContentSet = new HashSet<>();

        for (Content content : contentList1) {
            uniqueContentSet.add(getContentWithInfo(content));
        }

        for (Content content : contentList2) {
            uniqueContentSet.add(getContentWithInfo(content));
        }

        for (Content content : contentList3) {
            uniqueContentSet.add(getContentWithInfo(content));
        }

// 将Set中的元素重新添加回List中，以保持原有顺序
        finalContentList.clear();
        finalContentList.addAll(uniqueContentSet);
        log.info("finalContentList={}",finalContentList);
        // Return the result wrapped in ContentList
        return new ContentList((long) finalContentList.size(), finalContentList);
    }
    public String updateContent(String userId, ContentDTO request) {
//        log.info("Service: 当前线程id{}", Thread.currentThread().getId());

        // 根据 contentId 查找现有的内容
        Optional<Content> optionalContent = contentRepository.findById(request.getContentId());

        if (optionalContent.isEmpty()) {
            throw new IllegalArgumentException("Content not found for id: " + request.getContentId());
        }
        Content existingContent = optionalContent.get();
        // 检查是否为内容的所有者
        if (!existingContent.getUserId().equals(userId)) {
            throw new SecurityException("Unauthorized: You do not own this content.");
        }
        // 更新内容
        // 拷贝属性
        BeanUtils.copyProperties(request, existingContent);

        existingContent.setUpdatedAt(Util.getCurrentTimestamp());

        // 保存更新后的内容到 MongoDB
        Content updatedContent = contentRepository.save(existingContent);
        return updatedContent.getContentId();
    }

    public ContentWithInfo getContentWithInfo(Content content) {
        //完成对象转换
        // 构建 ContentWithInfo 对象
        ContentWithInfo contentWithInfo = ContentWithInfo.builder().build();
        BeanUtils.copyProperties(content,contentWithInfo);
        contentWithInfo.setUserInfo(userInfoService.getUserInfo(content.getUserId()));
        contentWithInfo.setLike(interService.getLikeCount(contentWithInfo.getContentId()));
        boolean isliked = interService.isLike(contentWithInfo.getContentId());
        contentWithInfo.setLiked(isliked);
        // 设置第一张图片的 URL（如果有媒体链接）
        if (content.getMediaUrls() != null && !content.getMediaUrls().isEmpty()) {
            contentWithInfo.setFirstPhoto(content.getMediaUrls().get(0));
        } else {
            contentWithInfo.setFirstPhoto(null);
        }
        return contentWithInfo;
    }

    public ContentList findContentList(PageQueryDTO pageQueryDTO) {
        // Extract parameters from DTO
        int page = pageQueryDTO.getPage();
        int pageSize = pageQueryDTO.getPageSize();

        // Validate inputs
        if (page < 1) {
            throw new ArgumentException("Page number must be greater than 0");
        }
        if (pageSize < 1) {
            throw new ArgumentException("Page size must be greater than 0");
        }

        // Calculate offset for pagination
        int offset = (page - 1) * pageSize;
        List<Content> contentList = new ArrayList<>();
        List<ContentWithInfo> finalContentList = new ArrayList<>();
        try{
            // Query MongoDB for content, sorted by "createdAt" in descending order
            Query query = new Query()
                    .with(Sort.by(Sort.Order.desc("updatedAt")))  // 按时间倒序排序
                    .skip(offset)                                // 跳过前 offset 条记录
                    .limit(pageSize);                            // 返回 pageSize 条记录
            query.addCriteria(Criteria.where("status").is("公开"));
            // 执行查询
            contentList = mongoTemplate.find(query, Content.class);
            finalContentList = new ArrayList<>();
            for(Content content: contentList){
//                log.info(content.toString());
                finalContentList.add(getContentWithInfo(content));
            }
            // Build result

        }
        catch (Exception e){
            log.error(e.getMessage());
        }
        ContentList contentListResult = new ContentList((long) finalContentList.size(), finalContentList);
        log.info("发现: MongoDB 查询结果：contentList={}", contentListResult);
        return contentListResult;
    }

    public ContentList getContentlist(String userName, PageQueryDTO pageQueryDTO){
        PageQueryVO pageQueryVO = pageQuery(userName,pageQueryDTO);
        log.info("pageQueryVO:{}",pageQueryVO);
        ContentList contentList = new ContentList(pageQueryVO.getTotal(),new ArrayList<>());
        for(Content content: pageQueryVO.getRecords()){
            contentList.getContentList().add(getContentWithInfo(content));
        }
        return contentList;
    }
    public PageQueryVO pageQuery(String userName, PageQueryDTO pageQueryDTO) {
        // Extract parameters from DTO
        int page = pageQueryDTO.getPage();
        int pageSize = pageQueryDTO.getPageSize();

        // Validate inputs
        if (page < 1) {
            throw new ArgumentException("Page number must be greater than 0");
        }
        if (pageSize < 1) {
            throw new ArgumentException("Page size must be greater than 0");
        }

        // Build query,根据userId是否为空判断是查询别人的还是自己的
        Query query = new Query();
        if(pageQueryDTO.getUserId()!=null){
//            query.addCriteria(Criteria.where("userId").is(userName).and("visibility").is("公开"));
            query.addCriteria(Criteria.where("userId").is(userName));
        }
        else{
            query.addCriteria(Criteria.where("userId").is(userName));
        }
        long total = mongoTemplate.count(query, Content.class);

        // Pagination
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        query.with(pageable);

        // Fetch paginated data
        List<Content> records = mongoTemplate.find(query, Content.class);

        // Build result
        PageQueryVO pageQueryVO = new PageQueryVO();
        pageQueryVO.setTotal(total);
        pageQueryVO.setRecords(records);
        log.info("查询结果：{},{}",total,records);
        return pageQueryVO;
    }
    public Content returnBlog(String contentId){
        // 构造查询条件
        Query query = new Query();
        query.addCriteria(Criteria.where("contentId").is(contentId)); // 假设 'id' 是主键字段

        // 使用 mongoTemplate 查询
        Content content = mongoTemplate.findOne(query, Content.class);

        // 如果查询结果为空，返回失败的结果
        if (content == null) {
            throw new ContentNotFoundException("Content can not be found by this contentId");
        }
        boolean isliked = interService.isLike(contentId);
        content.setLiked(isliked);
        // 返回成功的结果
        return content;
    }

}
