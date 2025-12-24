package com.pjh.springboot.common;

import lombok.Data;

/**
 * 统一返回结果类
 * @author football
 */
@Data
public class Result<T> {

    /** 状态码 */
    private Integer code;

    /** 消息 */
    private String msg;

    /** 数据 */
    private T data;

    /**
     * 私有构造方法
     */
    private Result() {}

    /**
     * 返回成功
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 返回成功数据
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 返回成功数据和消息
     */
    public static <T> Result<T> success(T data, String msg) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }

    /**
     * 返回成功消息
     */
    public static <T> Result<T> success(String msg) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }

    /**
     * 返回失败
     */
    public static <T> Result<T> error(String msg) {
        return error(500, msg);
    }

    /**
     * 返回失败
     */
    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }
}