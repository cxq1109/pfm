package com.pfm.pfmcommon.result;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code;   // 状态码（如 200 成功，500 失败）
    private String msg;     // 提示信息
    private T data;         // 核心数据

    // 成功静态方法（无数据返回）
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        return result;
    }

    // 成功静态方法（有数据返回）
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    // 失败静态方法
    public static <T> Result<T> fail(String msg) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMsg(msg);
        return result;
    }
}
