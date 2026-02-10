package com.yml.lotterysystem.controller.param;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.NotBlank;

import java.io.Serializable;

/**
 * User: YY_ang
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserPasswordLoginParam extends UserLoginParam implements Serializable {

    //手机或邮箱
    @NotBlank(message = "手机或邮箱不能为空！")
    private String loginName;

    //密码
    @NotBlank(message = "密码不能为空！")
    private String password;

}
