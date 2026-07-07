package com.example.common;

/**
 * 统一响应结果类
 */
public class Result<T> {
    private int code;
    private String msg;
    private T data;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Result() {
    }

    public Result(T data) {
        this.data = data;
    }

    /**
     * 成功响应（无数据）
     */
    public static Result success() {
        Result result = new Result<>();
        result.setCode(200);
        result.setMsg("请求成功");
        return result;
    }

    /**
     * 成功响应（带数据）
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>(data);
        result.setCode(200);
        result.setMsg("请求成功");
        return result;
    }
    /**
     * 成功响应（自定义消息）
     */
    public static <T> Result<T> success(String msg) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg(msg);
        return result;
    }
    /**
     * 错误响应（默认消息）
     */
    public static Result error() {
        Result result = new Result();
        result.setCode(500);
        result.setMsg("请求失败");
        return result;
    }
    /**
     * 错误响应（自定义消息）
     */
    public static Result error(String msg) {
        Result result = new Result();
        result.setCode(500);
        result.setMsg(msg);
        return result;
    }
    /**
     * 错误响应（自定义错误码和消息）
     */
    public static Result error(int code,String msg) {
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}
