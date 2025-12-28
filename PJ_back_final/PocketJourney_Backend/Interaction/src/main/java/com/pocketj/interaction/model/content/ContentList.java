package com.pocketj.interaction.model.content;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ContentList {
    private Long total;
    private List<ContentWithInfo> contentList;
}
