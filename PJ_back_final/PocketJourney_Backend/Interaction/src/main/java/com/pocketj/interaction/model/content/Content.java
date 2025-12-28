package com.pocketj.interaction.model.content;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "content")
public class Content {
    @Id
    private String contentId;
    private String title;
    private String body;
    private List<String> tags;
    private List<String> mediaUrls;
    private String status; // DRAFT, PUBLISHED, RENDING, DELETED
    private String visibility; // PUBLIC, PRIVATE
    private String userId;
    private String createdAt;
    private String updatedAt;
    private boolean isLiked;
//    private Integer like;
//    private Integer view;
}
