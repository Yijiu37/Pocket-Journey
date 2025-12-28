package com.pocketj.interaction.model.content;

import lombok.Data;

import java.io.Serializable;

@Data
public class PageQueryDTO implements Serializable {

    //用户姓名，用于查询其他用户
    private String userId;
//    private Long userId;

    //页码
    private int page;

    //每页显示记录数
    private int pageSize;

}
