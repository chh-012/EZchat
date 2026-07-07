package com.example;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/**
 * Spring Boot启动类
 */
@MapperScan("com.example.mapper")
@SpringBootApplication
public class Application {
    /**
     * 主方法，启动Spring Boot应用
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}

