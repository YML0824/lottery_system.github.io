package com.yml.lotterysystem.common.interceptor;

import com.yml.lotterysystem.common.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * User: YY_ang
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private static  final Logger logger = LoggerFactory.getLogger(LoginInterceptor.class);

    //预处理，业务请求之前调用
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)  {

        //获取请求头
        String token = request.getHeader("user_token");
        logger.info("获取Token：{}",token);
        logger.info("获取路径：{}",request.getRequestURI());

        //令牌解析
        Claims claims = JWTUtil.parseJWT(token);
        if (claims == null) {
            logger.info("解析令牌失败！");
            //设置状态为401
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        logger.info("解析JWT令牌成功！放行");
        return true;
    }
}
