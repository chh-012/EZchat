package com.example.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    /**
     * 配置静态资源处理器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String path = System.getProperty("user.dir") + "/files/";

        //第一个方法设置访问路径前缀，第二个方法设置资源路径(无需token校验)
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:" + path);
        WebMvcConfigurer.super.addResourceHandlers(registry);//可省略
    }
}
