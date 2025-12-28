package com.pocketj.interaction.controller;

import com.pocketj.interaction.model.content.ContentList;
import com.pocketj.interaction.service.ContentService;
import com.pocketj.interaction.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173") // 允许来自前端的跨域请求
@RestController
@Slf4j
@RequestMapping("/search")
public class SearchController {
    @Autowired
    private ContentService searchService;
    @GetMapping("{query}")
    public Result<ContentList> search(@PathVariable String query){
        ContentList contentList = searchService.search(query);
        return Result.success(contentList);
    }
}
