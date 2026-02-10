package com.yml.lotterysystem.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.yml.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.yml.lotterysystem.common.exception.ServiceException;
import com.yml.lotterysystem.common.utils.JWTUtil;
import com.yml.lotterysystem.common.utils.RegexUtil;
import com.yml.lotterysystem.controller.param.ShortMessageLoginParam;
import com.yml.lotterysystem.controller.param.UserLoginParam;
import com.yml.lotterysystem.controller.param.UserPasswordLoginParam;
import com.yml.lotterysystem.controller.param.UserRegisterParam;
import com.yml.lotterysystem.dao.dataobject.Encrypt;
import com.yml.lotterysystem.dao.dataobject.UserDO;
import com.yml.lotterysystem.dao.mapper.UserMapper;
import com.yml.lotterysystem.service.UserService;
import com.yml.lotterysystem.service.VerificationCodeService;
import com.yml.lotterysystem.service.dto.UserDTO;
import com.yml.lotterysystem.service.dto.UserLoginDTO;
import com.yml.lotterysystem.service.dto.UserRegisterDTO;
import com.yml.lotterysystem.service.enums.UserIdentityEnum;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * User: YY_ang
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private VerificationCodeService verificationCodeService;

    @Override
    public UserRegisterDTO register(UserRegisterParam param) {

        //校验注册信息
        checkRegisterInfo(param);

        // 加密私密数据（构造dao层请求）
        UserDO userDO = new UserDO();
        userDO.setUserName(param.getName());
        userDO.setEmail(param.getMail());
        userDO.setPhoneNumber(new Encrypt(param.getPhoneNumber()));
        userDO.setIdentity(param.getIdentity());
        //密码不为空才设置
        if (StringUtils.hasText(param.getPassword())) {
            //加密
            userDO.setPassword(DigestUtil.sha256Hex(param.getPassword()));
        }

        //保存数据
        userMapper.insert(userDO);

        //构造返回
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setUserId(userDO.getId());
        return userRegisterDTO;
    }

    @Override
    public UserLoginDTO login(UserLoginParam param) {
        UserLoginDTO userLoginDTO;
        //类型检查与类型转换，Java14以及以上版本
        if(param instanceof UserPasswordLoginParam loginParam) {
            //密码登录流程
            userLoginDTO = loginByUserPassword(loginParam);
        }else if(param instanceof ShortMessageLoginParam  loginParam) {
            //短信验证码登录流程
            userLoginDTO = loginByShortMessage(loginParam);
        }else{
            throw new ServiceException(ServiceErrorCodeConstants.LOGIN_INFO_NOT_EXIST);

        }
        return userLoginDTO;
    }

    @Override
    public List<UserDTO> findUserInfo(UserIdentityEnum userIdentityEnum) {
        String  identityString = userIdentityEnum == null ? null :userIdentityEnum.name();
        //查表
        List<UserDO> userDOList = userMapper.selectUserListByIdentity(identityString);
        List<UserDTO> userDTOList = userDOList.stream()
                .map(userDO ->{
                    UserDTO userDTO = new UserDTO();
                    //BeanUtils.copyProperties(userDO,userDTO);
                    userDTO.setUserId(userDO.getId());
                    userDTO.setUserName(userDO.getUserName());
                    userDTO.setEmail(userDO.getEmail());
                    userDTO.setPhoneNumber(userDO.getPhoneNumber().getValue());
                    userDTO.setIdentity(UserIdentityEnum.forName(userDO.getIdentity()));
                    return userDTO;
                }).collect(Collectors.toList());
        return userDTOList;
    }

    //短信验证码登录流程
    private UserLoginDTO loginByShortMessage(ShortMessageLoginParam loginParam) {
        if(!RegexUtil.checkMobile(loginParam.getLoginMobile())){
            throw  new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);

        }
        //获取用户数据
        UserDO userDO = userMapper.selectByPhoneNumber(new Encrypt(loginParam.getLoginMobile()));
        if(userDO == null){
            throw new ServiceException(ServiceErrorCodeConstants.USER_INFO_IS_EMPTY);
        }else if (StringUtils.hasText(loginParam.getMandatoryIdentity())
                && !loginParam.getMandatoryIdentity().equalsIgnoreCase(userDO.getIdentity())) {
            //不一致
            throw new ServiceException(ServiceErrorCodeConstants.IDENTITY_ERROR);
        }

        //校验验证码
        String code = verificationCodeService.getVerificationCode(loginParam.getMandatoryIdentity());

        if(!loginParam.getVerificationCode().equals(code)){
            throw new ServiceException(ServiceErrorCodeConstants.VERIFICATION_CODE_ERROR);
        }
        //塞入返回值(JWT令牌)
        Map<String ,Object> claim = new HashMap<>();
        claim.put("identity",userDO.getIdentity());
        claim.put("id",userDO.getId());
        String token = JWTUtil.genJwt(claim);
        UserLoginDTO  userLoginDTO = new UserLoginDTO();
        userLoginDTO.setToken(token);
        userLoginDTO.setIdentity(UserIdentityEnum.forName(userDO.getIdentity()));
        return userLoginDTO;
    }



    //密码登录流程
    private UserLoginDTO loginByUserPassword(UserPasswordLoginParam loginParam) {

        UserDO userDO = null;

         //判断手机登录还是邮箱登录，使用正则表达式
        if (RegexUtil.checkMail(loginParam.getLoginName())){
            //邮箱登录，根据邮箱查询用户表
            userDO =userMapper.selectByMail(loginParam.getLoginName());
        } else if (RegexUtil.checkMobile(loginParam.getLoginName())) {
            //手机号登录，根据手机号查询用户表
            userDO = userMapper.selectByPhoneNumber(new Encrypt(loginParam.getLoginName()));
        }else{
            throw new ServiceException(ServiceErrorCodeConstants.LOGIN_NOT_EXIST);
        }

        //校验登录信息
        if (userDO == null) {
            throw new ServiceException(ServiceErrorCodeConstants.USER_INFO_IS_EMPTY);
        }else if(StringUtils.hasText(loginParam.getMandatoryIdentity())
                && !loginParam.getMandatoryIdentity()
                             .equalsIgnoreCase(userDO.getIdentity())){
            //强制身份登录，身份校验不通过
            throw new ServiceException(ServiceErrorCodeConstants.IDENTITY_ERROR);
        }else if(!DigestUtil.sha256Hex(loginParam.getPassword())
                .equals(userDO.getPassword())){
            //校验密码不通过
            throw new ServiceException(ServiceErrorCodeConstants.PASSWORD_ERROR);
        }

        //塞入返回值(JWT令牌)
        Map<String ,Object> claim = new HashMap<>();
        claim.put("identity",userDO.getIdentity());
        claim.put("id",userDO.getId());
        String token = JWTUtil.genJwt(claim);
        UserLoginDTO  userLoginDTO = new UserLoginDTO();
        userLoginDTO.setToken(token);
        userLoginDTO.setIdentity(UserIdentityEnum.forName(userDO.getIdentity()));
        return userLoginDTO;
    }




    private void checkRegisterInfo(UserRegisterParam param) {
        if(param == null){
            throw new ServiceException(ServiceErrorCodeConstants.REGISTER_INFO_IS_EMPTY);
        }
        //校验邮箱格式 xxx@xxx.xxx
        if(!RegexUtil.checkMail(param.getMail())){
            throw new ServiceException(ServiceErrorCodeConstants.MAIL_ERROR);
        }
        //校验手机号格式
        if (!RegexUtil.checkMobile(param.getPhoneNumber())){
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_ERROR);
        }

        //校验身份信息
        if (UserIdentityEnum.forName(param.getIdentity()) == null){
            throw  new ServiceException(ServiceErrorCodeConstants.IDENTITY_ERROR);
        }
        //校验管理员密码必填
        //判断当前是不是管理员，是管理员没有填写密码就处理一下
        if (param.getIdentity().equalsIgnoreCase(UserIdentityEnum.ADMIN.name())
                && !StringUtils.hasText(param.getPassword())){
            throw new ServiceException(ServiceErrorCodeConstants.PASSWORD_IS_EMPTY);
        }

        //密码校验，至少6位
        if(StringUtils.hasText(param.getPassword())
                && !RegexUtil.checkPassword(param.getPassword())){
            throw new ServiceException(ServiceErrorCodeConstants.PASSWORD_ERROR);
        }
        //校验邮箱是否被使用
        if (checkMailUsed(param.getMail())){
            throw new ServiceException(ServiceErrorCodeConstants.MAIL_USED);
        }

        //校验手机号是否被使用
        if(checkPhoneNumberUsed(param.getPhoneNumber())){
            throw new ServiceException(ServiceErrorCodeConstants.PHONE_NUMBER_USED);
        }

    }

    //校验手机号是否被使用
    private boolean checkPhoneNumberUsed(@NotBlank(message = "用户电话不能为空！") String phoneNumber) {
        return userMapper.countByPhone(new Encrypt(phoneNumber)) > 0;
    }

    //校验邮箱是否被使用
    private boolean checkMailUsed(@NotBlank(message = "用户邮箱不能为空！") String mail) {
        return  userMapper.countByMail(mail) > 0;
    }
}
