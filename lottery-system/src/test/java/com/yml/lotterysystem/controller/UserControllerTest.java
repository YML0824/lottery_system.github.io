package com.yml.lotterysystem.controller;

import com.yml.lotterysystem.service.UserService;
import com.yml.lotterysystem.service.dto.UserDTO;
import com.yml.lotterysystem.service.enums.UserIdentityEnum;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User: YY_ang
 */
@SpringBootTest
class UserControllerTest {

    @Autowired
    private  UserService userService;

    @Test
    void findBaseUserInfo() {
        List<UserDTO> userDTOList = userService.findUserInfo(UserIdentityEnum.ADMIN);
        for (UserDTO userDTO : userDTOList) {
            System.out.println(userDTO.getUserId());
            System.out.println(userDTO.getUserName());
            System.out.println(userDTO.getIdentity().name());
        }
    }
}