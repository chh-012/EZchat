package com.example.config;

import java.lang.annotation.*;


/**
 * 权限授权注解
 * 用于标记需要权限验证的方法
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuthAccess {

}
