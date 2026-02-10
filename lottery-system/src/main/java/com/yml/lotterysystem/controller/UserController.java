package com.yml.lotterysystem.controller;

import com.yml.lotterysystem.common.errorcode.ControllerErrorCodeConstants;
import com.yml.lotterysystem.common.exception.ControllerException;
import com.yml.lotterysystem.common.pojo.CommonResult;
import com.yml.lotterysystem.common.utils.JacksonUtil;
import com.yml.lotterysystem.controller.param.ShortMessageLoginParam;
import com.yml.lotterysystem.controller.param.UserPasswordLoginParam;
import com.yml.lotterysystem.controller.param.UserRegisterParam;
import com.yml.lotterysystem.controller.result.BaseUserInfoResult;
import com.yml.lotterysystem.controller.result.UserLoginResult;
import com.yml.lotterysystem.controller.result.UserRegisterResult;
import com.yml.lotterysystem.service.UserService;
import com.yml.lotterysystem.service.VerificationCodeService;
import com.yml.lotterysystem.service.dto.UserDTO;
import com.yml.lotterysystem.service.dto.UserLoginDTO;
import com.yml.lotterysystem.service.dto.UserRegisterDTO;
import com.yml.lotterysystem.service.enums.UserIdentityEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * User: YY_ang
 */
@RequestMapping("/user")
@RestController
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;
    @Autowired
    private VerificationCodeService verificationCodeService;

    //TODO 注册接口待改善
    @RequestMapping("/register")
    public CommonResult<UserRegisterResult> userRegister(@Validated @RequestBody  UserRegisterParam param){
        //日志的打印
        logger.info("userRegister UserRegistryParam:{}", JacksonUtil.writeValueAsString(param));
        //调用Service层服务进行访问
        UserRegisterDTO userRegisterDTO = userService.register(param);

        //统一结果返回的处理
        return CommonResult.success(convertToUserRegisterResult(userRegisterDTO));
    }

    //发送验证码
    @RequestMapping("/verification-code/send")
    public CommonResult<Boolean> sendVerificationCode(String phoneNumber){
        logger.info("sendVerificationCode UserRegisterParam:{}", phoneNumber);
        verificationCodeService.sendVerificationCode(phoneNumber);
        return CommonResult.success(Boolean.TRUE);
    }


    //密码登录
    @RequestMapping("password/login")
    public CommonResult<UserLoginResult> userPasswordLogin(@Validated @RequestBody  UserPasswordLoginParam param){
        logger.info("userPasswordLogin UserRegisterParam:{}", JacksonUtil.writeValueAsString(param));
        UserLoginDTO userLoginDTO = userService.login(param);
        return CommonResult.success(convertToUserLoginResult(userLoginDTO));
    }



    //手机号验证码登录
    @RequestMapping("/message/login")
    public CommonResult<UserLoginResult> shortMessageLogin(@Validated @RequestBody ShortMessageLoginParam param){
        logger.info("shortMessageLogin ShortMessageLoginParam:{}", JacksonUtil.writeValueAsString(param));
        UserLoginDTO userLoginDTO = userService.login(param);
        return CommonResult.success(convertToUserLoginResult(userLoginDTO));
    }


    @RequestMapping("/base-user/find-list")
    public CommonResult<List<BaseUserInfoResult>> findBaseUserInfo(String identity){
        logger.info("findBaseUserInfo identity:{}", identity);
        List<UserDTO>  userDTOList = userService.findUserInfo(UserIdentityEnum.forName(identity));
        return CommonResult.success(converToList(userDTOList));

    }

    private List<BaseUserInfoResult> converToList(List<UserDTO> userDTOList) {
        if (CollectionUtils.isEmpty(userDTOList)) {
            return Arrays.asList();
        }

        return userDTOList.stream().map(userDTO -> {
            BaseUserInfoResult  baseUserInfoResult = new BaseUserInfoResult();
            baseUserInfoResult.setUserId(userDTO.getUserId());
            baseUserInfoResult.setUserName(userDTO.getUserName());
            baseUserInfoResult.setIdentity(userDTO.getIdentity().name());
            return baseUserInfoResult;
        }).collect(Collectors.toList());
    }

    //将返回的结果的格式转换一下
    private UserRegisterResult convertToUserRegisterResult(UserRegisterDTO userRegisterDTO) {

        UserRegisterResult result = new UserRegisterResult();

        if (userRegisterDTO == null) {
            throw new ControllerException(ControllerErrorCodeConstants.REGISTER_ERROR);
        }

        result.setUserId(userRegisterDTO.getUserId());
        return  result;
    }
    private UserLoginResult convertToUserLoginResult(UserLoginDTO userLoginDTO) {
        if(userLoginDTO == null){
            throw new ControllerException(ControllerErrorCodeConstants.LOGIN_ERROR);
        }
        UserLoginResult userLoginResult = new UserLoginResult();
        userLoginResult.setToken(userLoginDTO.getToken());
        userLoginResult.setIdentity(userLoginDTO.getIdentity().name());
        return userLoginResult;
    }

}
