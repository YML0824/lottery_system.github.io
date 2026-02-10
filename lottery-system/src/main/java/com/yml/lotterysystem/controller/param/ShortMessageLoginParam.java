package com.yml.lotterysystem.controller.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * User: YY_ang
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShortMessageLoginParam extends UserLoginParam implements Serializable {

    //登录的手机号码
    @NotBlank(message = "手机号码不能为空")
    private String loginMobile;

    //验证码
    @NotBlank(message = "验证码不能为空")
    private String verificationCode;

}
