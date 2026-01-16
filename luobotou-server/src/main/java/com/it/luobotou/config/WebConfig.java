package com.it.luobotou.config;

import com.it.luobotou.interceptor.RateLimitInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private RateLimitInterceptor rateLimitInterceptor;

    @Value("${upload.path:luobotou-upload}")
    private String uploadPath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/api/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置上传文件的访问路径
        String userHome = System.getProperty("user.dir");
        // 获取父目录（从 luobotou-server 到 luobotou）
        String parentDir = new File(userHome).getParent();
        String uploadLocation = "file:" + parentDir + "/" + uploadPath + "/";
        
        System.out.println("=== 静态资源配置 ===");
        System.out.println("当前工作目录: " + userHome);
        System.out.println("父目录: " + parentDir);
        System.out.println("上传路径: " + uploadPath);
        System.out.println("完整路径: " + uploadLocation);
        System.out.println("访问模式: /upload/**");
        System.out.println("===================");
        
        registry.addResourceHandler("/upload/**")
                .addResourceLocations(uploadLocation);
    }
}
