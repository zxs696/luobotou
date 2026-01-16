package com.it.luobotou.controller;

import com.it.luobotou.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${upload.path:luobotou-upload}")
    private String uploadPath;

    @Value("${upload.avatar-path:avatar}")
    private String avatarPath;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Long) {
            return (Long) authentication.getPrincipal();
        }
        return null;
    }

    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }

        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只能上传图片文件");
        }

        // 检查文件大小 (限制为2MB)
        if (file.getSize() > 2 * 1024 * 1024) {
            return Result.error("图片大小不能超过2MB");
        }

        try {
            // 使用项目根目录（luobotou-server的父目录）
            String userHome = System.getProperty("user.dir");
            
            // 获取父目录（从 luobotou-server 到 luobotou）
            Path parentDir = Paths.get(userHome).getParent();
            Path uploadDir = parentDir.resolve(uploadPath).resolve(avatarPath);
            
            // 创建目录（如果不存在）
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;

            // 保存文件
            Path filePath = uploadDir.resolve(filename);
            file.transferTo(filePath.toFile());

            // 返回访问URL
            String avatarUrl = "/upload/avatar/" + filename;
            return Result.success(avatarUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/avatar")
    public Result<?> deleteAvatar(@RequestParam String filename, HttpServletRequest request) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }

        try {
            String userHome = System.getProperty("user.dir");
            // 获取父目录
            Path parentDir = Paths.get(userHome).getParent();
            Path filePath = parentDir.resolve(uploadPath).resolve(avatarPath).resolve(filename);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                return Result.success("删除成功");
            } else {
                return Result.error("文件不存在");
            }
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    @GetMapping("/avatar/{filename}")
    public void getAvatar(@PathVariable String filename, HttpServletResponse response) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            String userHome = System.getProperty("user.dir");
            // 获取父目录
            Path parentDir = Paths.get(userHome).getParent();
            Path filePath = parentDir.resolve(uploadPath).resolve(avatarPath).resolve(filename);
            
            if (!Files.exists(filePath)) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            // 设置响应类型
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }
            response.setContentType(contentType);
            
            // 输出文件内容
            Files.copy(filePath, response.getOutputStream());
            response.getOutputStream().flush();
        } catch (IOException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
