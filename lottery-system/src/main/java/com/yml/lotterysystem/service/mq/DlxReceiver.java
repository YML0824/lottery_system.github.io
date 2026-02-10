package com.yml.lotterysystem.service.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.yml.lotterysystem.common.config.DirectRabbitConfig.*;

/**
 * User: YY_ang
 */

@Slf4j
@Component
@RabbitListener(queues = DLX_QUEUE_NAME)
public class DlxReceiver {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @RabbitHandler
    public void process( Map<String, String> message){

        //私信队列的处理方法

        log.info("开始处理异常消息！");
        rabbitTemplate.convertAndSend(EXCHANGE_NAME,ROUTING,message);

    }
}
