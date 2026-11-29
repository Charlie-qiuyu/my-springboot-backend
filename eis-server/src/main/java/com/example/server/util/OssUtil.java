package com.example.server.util;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.example.server.config.AliyunOssConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Component
@Slf4j
public class OssUtil {

    @Autowired(required = false)
    private OSS ossClient;

    @Autowired
    private AliyunOssConfig ossConfig;

    /**
     * 上传文件到OSS
     */
    public String uploadFile(MultipartFile file, String folder) {
        if (ossClient == null) {
            log.error("OSS客户端未初始化，请检查配置");
            throw new RuntimeException("文件上传服务不可用");
        }

        try {
            String originalFilename = file.getOriginalFilename();
            log.info("原始文件名: {}", originalFilename);

            // 生成新文件名
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFileName = UUID.randomUUID().toString().replace("-", "") + extension;

            // 构建文件路径
            String filePath = buildFilePath(folder, newFileName);
            log.info("文件路径: {}", filePath);

            // 设置对象元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());

            // 设置文件为公共读（使用 ObjectMetadata 方式）
            metadata.setObjectAcl(CannedAccessControlList.PublicRead);

            // 上传文件
            InputStream inputStream = file.getInputStream();
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossConfig.getBucketName(),
                    filePath,
                    inputStream,
                    metadata
            );

            ossClient.putObject(putObjectRequest);

            // 构建公开访问URL
            String baseUrl = ossConfig.getBaseUrl();
            if (baseUrl.endsWith("/")) {
                baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
            }
            String url = baseUrl + "/" + filePath;

            log.info("文件上传成功，URL: {}", url);
            return url;

        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage());
            throw new RuntimeException("文件上传失败");
        }
    }

    private String buildFilePath(String folder, String fileName) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        String datePath = sdf.format(new Date());
        return folder + "/" + datePath + "/" + fileName;
    }
}