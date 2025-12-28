package com.pocketj.interaction.controller;

import com.pocketj.interaction.service.COSService;
import com.pocketj.interaction.util.BaseContext;
import com.pocketj.interaction.util.Result;
import com.qcloud.cos.model.ObjectMetadata;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

@CrossOrigin(origins = "http://localhost:5173") // 允许来自前端的跨域请求
@Slf4j
@RestController
@RequestMapping("/file")
public class AvatarController {

    @Autowired
    private COSService cosService;

    @PostMapping("/upload")
//    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
    public Result<String> uploadAvatar(@RequestBody MultipartFile file) {

        try {
            log.info("尝试进行头像上传");
            log.info("{}***********{}",file,file.getInputStream());
            String fileUrl = cosService.uploadFile(file.getOriginalFilename(), file.getInputStream(), file.getSize());
            log.info("头像上传成功");
            return Result.success(fileUrl);
        } catch (Exception e) {
            log.info("尝试进行头像上传出错:{}",e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/delete")
    public Result<String> deleteAvatar(@RequestParam("fileUrl") String fileUrl) {
        try {
            log.info("尝试进行头像删除");
            cosService.deleteFile(fileUrl);
            log.info("头像删除成功");
            return Result.success("File deleted successfully.");
        } catch (Exception e) {
            log.info(e.getMessage());
            return Result.error(e.getMessage());
        }
    }

}
