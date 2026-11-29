package com.example.server.config;

import com.example.server.interceptor.JwtTokenAdminInterceptor;
import com.example.server.interceptor.JwtTokenUserInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

@Configuration
@Slf4j
public class WebMvcConfiguration extends WebMvcConfigurationSupport {

    @Autowired
    private JwtTokenAdminInterceptor jwtTokenAdminInterceptor;

    @Autowired
    private JwtTokenUserInterceptor jwtTokenUserInterceptor;

    @Override
    protected void addInterceptors(InterceptorRegistry registry) {
        log.info("========== 开始注册自定义拦截器 ==========");

        // 管理端拦截器 - 拦截 /admin/** 路径
        registry.addInterceptor(jwtTokenAdminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/employee/login");
        log.info("管理端拦截器注册完成");

        // 员工端拦截器 - 拦截 /user/** 路径（根据您的实际路径修改）
        registry.addInterceptor(jwtTokenUserInterceptor)
                .addPathPatterns("/user/**")// 修改为 /user/**
                .excludePathPatterns("/user/auth/login");

        log.info("员工端拦截器注册完成，拦截路径: /user/**");

        log.info("========== 拦截器注册完成 ==========");
    }

    @Override
    protected void addCorsMappings(CorsRegistry registry) {
        log.info("开始配置跨域规则...");
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
        log.info("跨域配置完成");
    }
}