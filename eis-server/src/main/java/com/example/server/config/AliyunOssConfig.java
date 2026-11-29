package com.example.server.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
@ConfigurationProperties(prefix = "alioss")  // 注意：这里是 alioss，不是 aliyun.oss
@Data
@Slf4j
public class AliyunOssConfig {

    private String endpoint;
    private String accessKeyId;
    private String accessKeySecret;
    private String bucketName;
    private String baseUrl;

    @Bean
    public OSS ossClient() {
        log.info("========== 初始化OSS客户端 ==========");
        log.info("endpoint: {}", endpoint);
        log.info("bucketName: {}", bucketName);
        log.info("accessKeyId: {}", accessKeyId != null ? (accessKeyId.substring(0, Math.min(8, accessKeyId.length())) + "***") : "null");
        log.info("accessKeySecret: {}", accessKeySecret != null ? "已配置" : "未配置");

        // 验证必要配置
        if (!StringUtils.hasText(accessKeyId)) {
            log.error("accessKeyId 未配置！");
            throw new RuntimeException("accessKeyId 未配置");
        }
        if (!StringUtils.hasText(accessKeySecret)) {
            log.error("accessKeySecret 未配置！");
            throw new RuntimeException("accessKeySecret 未配置");
        }
        if (!StringUtils.hasText(endpoint)) {
            log.error("endpoint 未配置！");
            throw new RuntimeException("endpoint 未配置");
        }
        if (!StringUtils.hasText(bucketName)) {
            log.error("bucketName 未配置！");
            throw new RuntimeException("bucketName 未配置");
        }

        try {
            OSS client = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
            log.info("OSS客户端初始化成功");
            log.info("===================================");
            return client;
        } catch (Exception e) {
            log.error("OSS客户端初始化失败: {}", e.getMessage(), e);
            throw new RuntimeException("OSS客户端初始化失败: " + e.getMessage());
        }
    }

    public String getBaseUrl() {
        if (StringUtils.hasText(baseUrl)) {
            return baseUrl;
        }
        return "https://" + bucketName + "." + endpoint;
    }
}