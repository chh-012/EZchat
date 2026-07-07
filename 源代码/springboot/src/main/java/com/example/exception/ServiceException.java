package com.example.exception;

import lombok.Getter;

/**
 * 自定义异常
 */
@Getter
public class ServiceException extends RuntimeException {
    private int code;

    /**
     * 构造方法，指定错误码和错误信息
     */
    public ServiceException(int code, String msg) {
        super(msg);
        this.code = code;
    }

    /**
     * 构造方法，使用默认错误码500
     */
    public ServiceException(String msg) {
        super(msg);
        this.code = 500;
    }

}
