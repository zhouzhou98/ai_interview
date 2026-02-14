package com.zhou.interview.aspect;


import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

/**
 * @author :suyuzhou
 * @date :20250717
 * @description 日志切面类
 */
@Aspect
@Component
@Order(1)
public class LogAspect {

    private final Logger log = LoggerFactory.getLogger(LogAspect.class);

    @Value("${spring.application.name}")
    private String appName;


    public LogAspect() {
        System.out.println(appName + " log aspect");
    }

    @Pointcut("execution(* com.zhou.interview.web.controller.*Controller.*(..)))")
    public void controllerPointcut() {
    }

    @Before("controllerPointcut()")
    public void doBefore(JoinPoint joinPoint) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) { return; }
        HttpServletRequest request = attributes.getRequest();
        String name = joinPoint.getSignature().getName();

        log.info("------------- Start -------------");
        log.info("Request Address: {} {}", request.getRequestURL().toString(), request.getMethod());
        log.info("Class Method: {}.{}", joinPoint.getSignature().getDeclaringTypeName(), name);
        log.info("Remote Address: {}", request.getRemoteAddr());

        Object[] args = joinPoint.getArgs();
        Object[] arguments = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof ServletRequest || args[i] instanceof ServletResponse || args[i] instanceof MultipartFile) {
                continue;
            }
            arguments[i] = args[i];
        }

        try {
            var objectMapper = new ObjectMapper();
            log.info("Request Parameters: {}", objectMapper.writeValueAsString(arguments));
        } catch (Exception e) {
            log.warn("Request Parameters serialization failed", e);
        }
    }

    @Around("controllerPointcut()")
    public Object doAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = proceedingJoinPoint.proceed();

        long endTime = System.currentTimeMillis();
        long finishTime = endTime - startTime;

        try {
            var objectMapper = new ObjectMapper();
            log.info("Returning Result: {}", objectMapper.writeValueAsString(result));
        } catch (Exception e) {
            log.warn("Returning Result serialization failed", e);
        }
        log.info("------------- End. Time Elapsed: {} ms -------------", finishTime);
        return result;
    }
}
