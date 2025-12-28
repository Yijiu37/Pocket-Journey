package com.pocketj.interaction.model.comment;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CommentList {
    private Integer total;
    private List<Comment> comments;
}
