package com.yml.lotterysystem.service.dto;

import com.yml.lotterysystem.service.enums.UserIdentityEnum;
import lombok.Data;

/**
 * User: YY_ang
 */

@Data
public class UserLoginDTO {

    //JWT令牌
    private String token;

    //登录身份
    private UserIdentityEnum identity;


}
