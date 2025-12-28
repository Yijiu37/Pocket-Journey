package com.pocketj.interaction.util;

import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * jwt令牌校验的拦截器
 */
@Component
@Slf4j
public class JwtTokenUserInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 校验jwt
     *
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */
//    @Override
//    public void postHandle(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response, Object handler, org.springframework.web.servlet.ModelAndView modelAndView) throws Exception {
//        // 在请求处理后但在视图渲染前执行
//        System.out.println("拦截器: postHandle 方法被调用");
//    }
//
//    @Override
//    public void afterCompletion(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response, Object handler, Exception ex) throws Exception {
//        // 在整个请求完成后执行，通常用于资源清理
//        System.out.println("拦截器: afterCompletion 方法被调用");
//    }
    @Override
    public boolean preHandle(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response, Object handler) throws Exception {
//        log.info("拦截器：当前线程id" + Thread.currentThread().getId());
        //判断当前拦截到的是Controller的方法还是其他资源
        if (!(handler instanceof HandlerMethod)) {
            //当前拦截到的不是动态方法，直接放行
            return true;
        }

        //1、从请求头中获取令牌
        String token = request.getHeader(jwtProperties.getUserTokenName());
//        String token = request.getHeader("Authorization");

//        log.info("token:{}",token);
        //2、校验令牌
        try {
//            log.info("jwt校验:{}", token);
            Claims claims = JwtUtil.parseJWT(jwtProperties.getUserSecretKey(), token);
//            Long empId = Long.valueOf(claims.get("empId").toString());
            String userName = String.valueOf(claims.get("userId").toString());
//            log.info("当前用户名：{}", userName);
//            System.out.println("当前用户id："+empId);
            BaseContext.setCurrentId(userName);
            log.info("收到新的请求,当前用户id：{}", BaseContext.getCurrentId());
            //3、通过，放行
            return true;
        } catch (Exception ex) {
            //4、不通过，响应401状态码
            log.info(ex.getMessage());
            log.info("请求被拦截！");
            response.setStatus(401);
            return false;
        }
    }
//    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
//
//    }
}
