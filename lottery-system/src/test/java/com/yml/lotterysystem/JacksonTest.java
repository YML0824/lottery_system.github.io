package com.yml.lotterysystem;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yml.lotterysystem.common.pojo.CommonResult;
import com.yml.lotterysystem.common.utils.JacksonUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

/**
 * User: YY_ang
 * 序列化对象和反序列化对象
 */
@SpringBootTest
public class JacksonTest {

    @Test
    void jacksonTest(){
        ObjectMapper objectMapper = new ObjectMapper();
        CommonResult<String> result = CommonResult.error(500,"系统错误");
        String str;

        //序列化对象
        try {
            str = objectMapper.writeValueAsString(result);
            System.out.println(str);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        //反序列化
        try {
            CommonResult<String> readResult = objectMapper.readValue(str, CommonResult.class);
            System.out.println(readResult.getCode()+readResult.getMessage());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        //List序列化
        List<CommonResult<String>> commonResults = Arrays.asList(
                CommonResult.success("success1"),
                CommonResult.success("success2")
        );
        try {
            str = objectMapper.writeValueAsString(commonResults);
            System.out.println(str);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        //List的反序列化
        JavaType javaType = objectMapper.getTypeFactory().
                constructParametricType(List.class, CommonResult.class);
        try {
            commonResults = objectMapper.readValue(str,javaType);
            for (CommonResult<String> commonResult : commonResults) {
                System.out.println(commonResult.getData());
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

    }

    @Test
    void JacksonUtilTest(){
        CommonResult<String> commonResult = CommonResult.success("success1");
        String str;

        //序列化
        str = JacksonUtil.writeValueAsString(commonResult);
        System.out.println(str);

        //反序列化
        commonResult = JacksonUtil.readValue(str,CommonResult.class);
        System.out.println(commonResult.getData());


        //序列化 list
        List<CommonResult<String>> commonResults = Arrays.asList(
                CommonResult.success("success1"),
                CommonResult.success("success2")
        );
        str = JacksonUtil.writeValueAsString(commonResults);
        System.out.println(str);

        //反序列化
        commonResults = JacksonUtil.readListValue(str,CommonResult.class);
        for (CommonResult<String> commonResult1 : commonResults) {
            System.out.println(commonResult1.getData());
        }

    }

}
