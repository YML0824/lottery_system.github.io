package com.yml.lotterysystem.common.utils;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User: YY_ang
 */
@SpringBootTest
class RedisUtilTest {

    @Autowired
    private RedisUtil redisUtil;

    @Test
    void redisUtil() {
        redisUtil.set("key1", "value1");
        redisUtil.set("key2", "value2");
        redisUtil.set("key3", "value3",60L);
        System.out.println("=====================================");
        System.out.println(redisUtil.hasKey("key1"));
        System.out.println(redisUtil.hasKey("key2"));
        System.out.println(redisUtil.hasKey("key3"));
        System.out.println("=====================================");
        System.out.println(redisUtil.get("key1"));
        System.out.println(redisUtil.get("key2"));
        System.out.println(redisUtil.get("key3"));
        System.out.println("=====================================");
        redisUtil.delete("key1");
        redisUtil.delete("key2");
        System.out.println("=====================================");
        System.out.println(redisUtil.hasKey("key1"));
        System.out.println(redisUtil.hasKey("key2"));
        System.out.println(redisUtil.hasKey("key3"));
    }

}