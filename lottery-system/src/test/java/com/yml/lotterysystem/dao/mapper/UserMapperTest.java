package com.yml.lotterysystem.dao.mapper;

import com.yml.lotterysystem.dao.dataobject.Encrypt;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User: YY_ang
 */
@SpringBootTest
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    @Test
    void countByMail() {
        Integer i = userMapper.countByMail("2082737266@qq.com");
        System.out.println(i);
    }

    @Test
    void countByPhone() {
        Integer i = userMapper.countByPhone(new Encrypt("18924404072"));
        System.out.println(i);
    }
}