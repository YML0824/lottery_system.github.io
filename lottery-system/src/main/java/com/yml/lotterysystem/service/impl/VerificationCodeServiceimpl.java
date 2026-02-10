package com.yml.lotterysystem.service.impl;

import com.yml.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.yml.lotterysystem.common.exception.ServiceException;
import com.yml.lotterysystem.common.utils.*;
import com.yml.lotterysystem.service.VerificationCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * User: YY_ang
 */
@Service
public class VerificationCodeServiceimpl implements VerificationCodeService {
    //对于Redis里面的Key需要标准化：为了区分业务，应该给Key定义前缀
    //VerificationCode_13111111111111111111: 1234
    //User_121:userInfo
    private static final String VERIFICATION_CODE_PREFIX = "VERIFICATION_CODE_";
    private static final Long VERIFICATION_CODE_TIMEOUT = 60L;
    private static final String VERIFICATION_CODE_TEMPLATE_CODE = "100001";
    @Autowired
    private SMSUtil smsUtil;

    @Autowired
    private RedisUtil redisUtil;


    @Override
    public void sendVerificationCode(String phoneNumber) {
        //验证手机号
        if(!RegexUtil.checkMobile(phoneNumber)){
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }

        //生送随机验证码
        String captcha = CaptchaUtil.getCaptcha(4);

        //发生验证码
        Map<String,String> map = new HashMap<>();
        map.put("code",captcha);
        smsUtil.sendMessage(
                VERIFICATION_CODE_TEMPLATE_CODE
                ,phoneNumber
                , JacksonUtil.writeValueAsString(map));


        //缓存验证码
        //131xxxxxxx:captcha
        redisUtil.set(VERIFICATION_CODE_PREFIX + phoneNumber ,captcha, VERIFICATION_CODE_TIMEOUT);


    }

    @Override
    public String getVerificationCode(String phoneNumber) {
        //验证手机号
        if(!RegexUtil.checkMobile(phoneNumber)){
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }

        return redisUtil.get(VERIFICATION_CODE_PREFIX + phoneNumber);
    }
}
