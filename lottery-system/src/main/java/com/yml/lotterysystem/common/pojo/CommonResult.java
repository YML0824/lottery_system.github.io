package com.yml.lotterysystem.common.pojo;

import com.yml.lotterysystem.common.errorcode.ErrorCode;
import com.yml.lotterysystem.common.errorcode.GlobalErrorCodeConstants;
import lombok.Data;
import org.springframework.util.Assert;

import java.io.Serializable;

/**
 * User: YY_ang
 */
@Data
public class CommonResult <T> implements Serializable {
    /**
     *返回的错误码
     */
    private Integer code;
    /**
     *正常返回数据
     */
    private T data;
    /**
     *错误码描述
     */
    private String message;

    public static <T>  CommonResult<T> success(T data) {
        CommonResult<T> result = new CommonResult<T>();
        result.code = GlobalErrorCodeConstants.SUCCESS.getCode();
        result.data = data;
        result.message = "success";
        return result;
    }

    public static <T>  CommonResult<T> error(Integer code, String message) {
        Assert.isTrue(!GlobalErrorCodeConstants.SUCCESS.getCode().equals(code),
                "code 不是错误的异常");
        CommonResult<T> result = new CommonResult<T>();
        result.code = code;
        result.message = message;
        return result;

    }
    public static <T>  CommonResult<T> error(ErrorCode errorCode) {
        return error(errorCode.getCode(), errorCode.getMsg());
    }



}
