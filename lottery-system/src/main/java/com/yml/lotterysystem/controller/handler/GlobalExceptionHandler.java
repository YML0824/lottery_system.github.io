package com.yml.lotterysystem.controller.handler;

import com.yml.lotterysystem.common.errorcode.GlobalErrorCodeConstants;
import com.yml.lotterysystem.common.exception.ControllerException;
import com.yml.lotterysystem.common.exception.ServiceException;
import com.yml.lotterysystem.common.pojo.CommonResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * User: YY_ang
 */
@RestControllerAdvice  //可以捕获全局抛的异常
public class GlobalExceptionHandler {

    private final static Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    //处理Service层的异常
    @ExceptionHandler(value = ServiceException.class)
    public CommonResult<?> handleServiceException(ServiceException e) {
        //打错误日志
        logger.error("serviceException:", e);

        //构造错误结果
        return CommonResult.error(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getCode(),e.getMessage());
    }

    //处理Controller层的异常
    @ExceptionHandler(value = ControllerException.class)
    public CommonResult<?> handleControllerException(ControllerException e) {
        //打错误日志
        logger.error("ControllerException:", e);

        //构造错误结果
        return CommonResult.error(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getCode(),e.getMessage());
    }


    //处理Controller层的异常
    @ExceptionHandler(value = Exception.class)
    public CommonResult<?> handleException(Exception e) {
        //打错误日志
        logger.error("服务异常:", e);

        //构造错误结果
        return CommonResult.error(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getCode(),e.getMessage());
    }



}
