package com.pocketj.interaction.model.content;

import lombok.Data;

import java.util.List;

@Data
public class ContentDTO {
//    @NotEmpty
    private String title;
//    @NotEmpty
    private String body;
    private List<String> tags;
    private List<String> mediaUrls;
    private String status;//草稿，公开，待审核，删除
    private String visibility; // 公开和仅自己可见
    private String contentId;
}
