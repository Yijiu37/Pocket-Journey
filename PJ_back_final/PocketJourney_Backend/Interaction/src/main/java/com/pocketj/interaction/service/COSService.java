package com.pocketj.interaction.service;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.http.HttpMethodName;
import com.qcloud.cos.model.*;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.region.Region;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;
import java.util.UUID;
@Slf4j
@Service
public class COSService {

    private final COSClient cosClient;
    private final String bucketName;
    private final String baseUrl;

    public COSService(
            @Value("${tencent.cos.secretId}") String secretId,
            @Value("${tencent.cos.secretKey}") String secretKey,
            @Value("${tencent.cos.region}") String region,
            @Value("${tencent.cos.bucketName}") String bucketName,
            @Value("${tencent.cos.baseUrl}") String baseUrl) {

        COSCredentials credentials = new BasicCOSCredentials(secretId, secretKey);
        ClientConfig clientConfig = new ClientConfig(new Region(region));
        this.cosClient = new COSClient(credentials, clientConfig);
        this.bucketName = bucketName;
        this.baseUrl = baseUrl;
    }

    public String uploadFile(String fileName, InputStream inputStream, long fileSize) {
        try {
            String objectKey = "images/" + UUID.randomUUID() + "_" + fileName; // 文件路径
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(fileSize);
//            File localFile = new File("D:\\desktop\\AcadamicEnglish\\graph.png");
            log.info("上传:{}****{}****{}****{}",bucketName, objectKey, inputStream.toString(), metadata);
            PutObjectRequest putRequest = new PutObjectRequest(bucketName, objectKey, inputStream, metadata);
            cosClient.putObject(putRequest);
            return baseUrl + "/" + objectKey; // 返回文件访问URL
        }
        catch (Exception e){
            log.info(e.getMessage());
        }
        return null;
    }

    public void deleteFile(String fileUrl) {
        String objectKey = fileUrl.replace(baseUrl + "/", "");
        cosClient.deleteObject(bucketName, objectKey);
    }

}
