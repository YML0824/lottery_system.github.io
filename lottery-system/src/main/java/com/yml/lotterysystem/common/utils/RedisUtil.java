package com.yml.lotterysystem.common.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * User: YY_ang
 */
@Configuration
public class RedisUtil {

    private static final Logger logger = LoggerFactory.getLogger(RedisUtil.class);

    /**
     * RedisTemplate:
     * StringRedisTemplate
     *
     * 序列化方式不同（核心区别）
     * RedisTemplate：
     * 默认使用 JdkSerializationRedisSerializer
     * 存储时，key 和 value 都会被 Java序列化（二进制格式）
     * 在 Redis 中看到的是乱码/二进制数据
     * StringRedisTemplate：
     * 默认使用 StringRedisSerializer
     * key 和 value 都存储为 可读的字符串
     * 与 Redis 命令行操作结果一致
     *
     */

    //----------------------------String------------------------------
    /*
     * 设置值
     */
     @Autowired
    private StringRedisTemplate  stringRedisTemplate;

     public boolean set(String key, String value) {
         try{
             stringRedisTemplate.opsForValue().set(key, value);
             return true;
         }catch (Exception e){
             logger.error("RedisUtil error ,set({}, {} )",key,value,e);
             return false;

         }

     }
     /*
      * 设置值，设置过期时间
      *
      */
    public boolean set(String key, String value, Long expireTime) {
        try{
            stringRedisTemplate.opsForValue().set(key, value, expireTime, TimeUnit.SECONDS);
            return true;
        }catch (Exception e){
            logger.error("RedisUtil error ,set({}, {}, {} )",key,value,expireTime,e);
            return false;

        }
    }

     /*
      * 获取值
      */
     public String get(String key) {
         try{
             return StringUtils.hasText(key)
                     ? stringRedisTemplate.opsForValue().get(key)
                     : null;
         }catch (Exception e){
             logger.error("RedisUtil error ,get({})",key,e);
             return null;
         }

     }

     /*
      * 删除值
      */
     public boolean delete(String... key) {
         try{
             if(key!=null && key.length>0){
                 if (key.length==1){
                     stringRedisTemplate.delete(key[0]);
                 }else {
                     stringRedisTemplate.delete(
                             (Collection<String>)CollectionUtils.arrayToList(key)
                     );
                 }

             }
             return true;
         }catch (Exception e){
             logger.error("RedisUtil error ,delete({})",key,e);
             return false;
         }
     }


     /*
      * 判断Key是否存在
      */
     public boolean hasKey(String key) {
         try{
             return StringUtils.hasText(key)
                     ? stringRedisTemplate.hasKey(key)
                     : false;
         }catch (Exception e){
             logger.error("RedisUtil error ,hasKey({})",key,e);
             return false;
         }

     }





}
