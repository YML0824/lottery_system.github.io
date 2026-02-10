package com.yml.lotterysystem.common.errorcode;

import lombok.Data;

/**
 * User: YY_ang
 */
@Data
public class ErrorCode {
    /*
     * 错误码
     */
    private final Integer code;
    /*
     * 错误描述
     */
    private final String msg;
    public ErrorCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
