package com.pocketj.interaction.model.content;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageQueryVO implements Serializable {

    private long total; //总记录数

    private List<Content> records; //当前页数据集合

}