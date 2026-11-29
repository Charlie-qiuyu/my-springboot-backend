package com.example.server.controller.common;

import com.example.common.result.Result;
import com.example.server.util.OssUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/common/upload")
@Api(tags = "文件上传")
@Slf4j
public class FileUploadController {

    @Autowired
    private OssUtil ossUtil;

    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    @ApiOperation("上传头像")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        log.info("上传头像，文件名: {}", file.getOriginalFilename());

        // 验证文件类型
        if (!isImageFile(file)) {
            return Result.error("只能上传图片文件");
        }

        // 验证文件大小（限制5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("文件大小不能超过5MB");
        }

        try {
            // 上传文件到OSS
            String url = ossUtil.uploadFile(file, "avatar");

            Map<String, String> result = new HashMap<>();
            result.put("url", url);

            return Result.success(result);
        } catch (Exception e) {
            log.error("上传头像失败: {}", e.getMessage());
            return Result.error("上传失败");
        }
    }

    /**
     * 上传商品图片
     */
    @PostMapping("/product")
    @ApiOperation("上传商品图片")
    public Result<Map<String, String>> uploadProductImage(@RequestParam("file") MultipartFile file) {
        log.info("上传商品图片，文件名: {}", file.getOriginalFilename());

        // 验证文件类型
        if (!isImageFile(file)) {
            return Result.error("只能上传图片文件");
        }

        // 验证文件大小（限制10MB）
        if (file.getSize() > 10 * 1024 * 1024) {
            return Result.error("文件大小不能超过10MB");
        }

        try {
            String url = ossUtil.uploadFile(file, "product");

            Map<String, String> result = new HashMap<>();
            result.put("url", url);

            return Result.success(result);
        } catch (Exception e) {
            log.error("上传商品图片失败: {}", e.getMessage());
            return Result.error("上传失败");
        }
    }

    /**
     * 上传任务附件
     */
    @PostMapping("/task")
    @ApiOperation("上传任务附件")
    public Result<Map<String, String>> uploadTaskAttachment(@RequestParam("file") MultipartFile file) {
        log.info("上传任务附件，文件名: {}", file.getOriginalFilename());

        // 验证文件大小（限制20MB）
        if (file.getSize() > 20 * 1024 * 1024) {
            return Result.error("文件大小不能超过20MB");
        }

        try {
            String url = ossUtil.uploadFile(file, "task");

            Map<String, String> result = new HashMap<>();
            result.put("url", url);

            return Result.success(result);
        } catch (Exception e) {
            log.error("上传任务附件失败: {}", e.getMessage());
            return Result.error("上传失败");
        }
    }

    /**
     * 判断是否为图片文件
     */
    private boolean isImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && (
                contentType.equals("image/jpeg") ||
                        contentType.equals("image/jpg") ||
                        contentType.equals("image/png") ||
                        contentType.equals("image/gif") ||
                        contentType.equals("image/bmp")
        );
    }
}