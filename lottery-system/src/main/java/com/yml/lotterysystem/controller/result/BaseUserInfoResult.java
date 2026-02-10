package com.yml.lotterysystem.controller.result;

import lombok.Data;

import java.io.Serializable;

/**
 * User: YY_ang
 */
@Data
public class BaseUserInfoResult implements Serializable {

    //人员id
    private Long userId;

    //人员姓名
    private String userName;

    //人员身份
    private String identity;
}
