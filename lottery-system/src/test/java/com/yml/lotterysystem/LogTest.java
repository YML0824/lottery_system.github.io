package com.yml.lotterysystem;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: YY_ang
 * Date: 2025-12-04
 * Time: 1:14
 */
@SpringBootTest
public class LogTest {
    private  final static Logger logger = LoggerFactory.getLogger(LogTest.class);

    @Test
    void logTest(){
        System.out.println("hello world");
        logger.info("hello world");
    }
}
