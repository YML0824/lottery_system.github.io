package com.yml.lotterysystem.common.utils;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User: YY_ang
 */
@SpringBootTest
class SMSUtilTest {

    @Autowired
    private SMSUtil smsUtil;

    @Test
    void sendMessage() {
        // 先测试最简单的场景
        smsUtil.sendMessage(
                "100001",
                "18924404072",
                "{\"code\":\"123456\"}"
        );
    }



}