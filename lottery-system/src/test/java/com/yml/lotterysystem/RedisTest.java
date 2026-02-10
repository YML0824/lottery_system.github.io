package com.yml.lotterysystem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * User: YY_ang
 */
@SpringBootTest
public class RedisTest {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
     void testRedis(){
        //操作值opsForValue
        stringRedisTemplate.opsForValue().set("key","value");
        System.out.println("从Redis获取值" +  stringRedisTemplate.opsForValue().get("key"));


    }
}
