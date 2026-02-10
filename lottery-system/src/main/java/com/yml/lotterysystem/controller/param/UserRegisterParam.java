package com.yml.lotterysystem.controller.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * User: YY_ang
 */
@Data
public class UserRegisterParam implements Serializable {

    //姓名
    @NotBlank(message = "用户姓名不能为空！")
    private String name;

    //邮箱地址
    @NotBlank(message = "用户邮箱不能为空！")
    private String mail;

    //电话
    @NotBlank(message = "用户电话不能为空！")
    private String phoneNumber;

    /*
     * 密码
     * 普通用户不设置密码
     */
    private String password;

    //身份信息
    /**
     * @see
     */
    @NotBlank(message = "身份信息不能为空！")
    private String identity;
}
