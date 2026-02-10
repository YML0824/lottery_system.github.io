package com.yml.lotterysystem.common.utils;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User: YY_ang
 */

@SpringBootTest
class MailUtilTest {

    @Autowired
    private MailUtil mailUtil;

    @Test
    void sendSampleMail() {
        mailUtil.sendSampleMail("18924404072@163.com", "测试邮件", "这是一封测试邮件");
    }
}