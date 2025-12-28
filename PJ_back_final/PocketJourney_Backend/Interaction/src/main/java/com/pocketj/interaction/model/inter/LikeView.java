package com.pocketj.interaction.model.inter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LikeView {
    private Integer likeCount;
    private Integer viewCount;
}
