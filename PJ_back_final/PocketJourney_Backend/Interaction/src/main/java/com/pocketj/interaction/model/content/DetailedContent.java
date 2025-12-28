package com.pocketj.interaction.model.content;

import com.pocketj.interaction.model.comment.CommentList;
import com.pocketj.interaction.model.inter.LikeView;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DetailedContent {
    private Content content;
    private LikeView likeView;
    private CommentList commentList;
}
//博客所有图片+关联评论列表（或许是id？）+作者id+博客标题+博客内容+博客发布时间+博客点赞数+观看人数（所有跟这个博客id有关的详细信息）