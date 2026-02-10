package com.yml.lotterysystem.common.utils;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.boot.json.JsonParseException;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.jar.JarException;

/**
 * 单例模式的实现，用于提供全局唯一的 ObjectMapper 实例  --饿汉模式实现单列
 * 1. 核心设计思路
 * 确保整个应用中只有一个 ObjectMapper 实例
 * 提供全局访问点
 * 避免重复创建 ObjectMapper（创建成本较高）
 * 优点：
 * 线程安全：静态变量在类加载时初始化，JVM保证线程安全
 * 延迟加载：类被首次使用时才初始化（虽然不是严格意义上的懒加载）
 * 不可变：final 修饰确保实例不会被替换
 * 全局访问：通过静态方法获取实例
 */
public class JacksonUtil {
    //1.私有的构造器，防止外部实例化
    private JacksonUtil() {

    }
    /**
     * 单例
     */
    //2.静态常量-类加载是初始化
    private final static ObjectMapper OBJECT_MAPPER;
    //静态代码块--初始化配置
    static {
        OBJECT_MAPPER = new ObjectMapper();
        OBJECT_MAPPER.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        OBJECT_MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
    //全局访问方法
    public static ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }

    private static  <T> T tryParse(Callable<T> parser) {
        return tryParse(parser, JarException.class);
    }


    private static  <T> T tryParse(Callable<T> parser, Class<? extends Exception> check) {
        try {
            return (T)parser.call();
        } catch (Exception ex) {
            if (check.isAssignableFrom(ex.getClass())) {
                throw new JsonParseException(ex);
            }
                throw new IllegalStateException(ex);

        }
    }
    /**
     * 序列化方法
     */
    public static String writeValueAsString(Object object) {
        return  JacksonUtil.tryParse(()->{
            return JacksonUtil.getObjectMapper().writeValueAsString(object);
        });
    }


    /*
     * @author MartinYang
     * 反序列化
     * @params:
     * @returns:
     */
    public static <T> T readValue(String content, Class<T> valueType) {
        return JacksonUtil.tryParse(()->{
            return JacksonUtil.getObjectMapper().readValue(content, valueType);
        });
    }

    /*
     * @author MartinYang
     * 反序列化List
     * @params:
     * @returns:
     */
    public static <T> T readListValue(String content, Class<?> paramClasses) {
        JavaType javaType = JacksonUtil.getObjectMapper().getTypeFactory().
                constructParametricType(List.class, paramClasses);
        return JacksonUtil.tryParse(()->{
            return JacksonUtil.getObjectMapper().readValue(content, javaType);
        });
    }



}
