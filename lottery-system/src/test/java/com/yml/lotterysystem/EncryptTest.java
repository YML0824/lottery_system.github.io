package com.yml.lotterysystem;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.symmetric.AES;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.charset.StandardCharsets;

/**
 * User: YY_ang
 */
@SpringBootTest
public class EncryptTest {

    //密码 hash sha256
    @Test
    void sha256Test(){
        String encrypt = DigestUtil.sha256Hex("123456789");
        System.out.println(encrypt);
    }

    //手机号 对此加密 aes
    @Test
    void aesTest(){
        //密钥
        byte[] KET = "123456789abcdefg".getBytes(StandardCharsets.UTF_8);
        //构建
        AES aes = SecureUtil.aes(KET);
        //加密
        String s = aes.encryptHex("123456789");

        System.out.println(s);

        //解密
        System.out.println(aes.decryptStr(s));
    }
}

