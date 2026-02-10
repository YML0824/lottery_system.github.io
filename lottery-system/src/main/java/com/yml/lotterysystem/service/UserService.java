package com.yml.lotterysystem.service;

import com.yml.lotterysystem.controller.param.UserLoginParam;
import com.yml.lotterysystem.controller.param.UserPasswordLoginParam;
import com.yml.lotterysystem.controller.param.UserRegisterParam;
import com.yml.lotterysystem.service.dto.UserDTO;
import com.yml.lotterysystem.service.dto.UserLoginDTO;
import com.yml.lotterysystem.service.dto.UserRegisterDTO;
import com.yml.lotterysystem.service.enums.UserIdentityEnum;

import java.util.List;

/**
 * User: YY_ang
 */
public interface UserService {

    //用户注册
    UserRegisterDTO register(UserRegisterParam param);

    //用户登录
    UserLoginDTO login(UserLoginParam param);


    //根据身份查询人员列表，如果为空查询各个身份列表
    List<UserDTO> findUserInfo(UserIdentityEnum userIdentityEnum);
}
