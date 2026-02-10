package com.yml.lotterysystem.service.impl;

import com.yml.lotterysystem.service.VerificationCodeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * User: YY_ang
 */
@SpringBootTest
class VerificationCodeServiceimplTest {
    @Autowired
    private VerificationCodeService verificationCodeService;

    @Test
    void sendVerificationCode() {
        verificationCodeService.sendVerificationCode("18924404072");

    }

    @Test
    void getVerificationCode() {
        System.out.println(verificationCodeService.getVerificationCode("18924404072"));
    }
}