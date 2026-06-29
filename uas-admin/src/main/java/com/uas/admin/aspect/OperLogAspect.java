package com.uas.admin.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uas.admin.domain.entity.OperationLog;
import com.uas.admin.service.OperationLogService;
import com.uas.admin.annotation.OperLog;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志切面
 * 自动拦截带有 @OperLog 注解的方法，记录操作日志
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private final OperationLogService operationLogService;
    private final ObjectMapper objectMapper;

    @Around("@annotation(com.uas.admin.annotation.OperLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取请求信息
        HttpServletRequest request = getRequest();

        // 获取方法上的注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperLog operLog = method.getAnnotation(OperLog.class);

        long startTime = System.currentTimeMillis();
        OperationLog operationLog = new OperationLog();
        operationLog.setModule(operLog.module());
        operationLog.setDescription(operLog.description());
        operationLog.setOperationType(operLog.operationType());
        operationLog.setMethod(method.getName());
        operationLog.setRequestMethod(request.getMethod());
        operationLog.setDeleted(0);

        // 设置用户信息
        try {
            Object loginId = StpUtil.getLoginId();
            if (loginId != null) {
                operationLog.setUserId(Long.parseLong(loginId.toString()));
                Object username = StpUtil.getSession().get("username");
                if (username != null) {
                    operationLog.setUsername(username.toString());
                }
            }
        } catch (Exception e) {
            // 未登录时不设置用户信息
        }

        // 设置请求信息
        operationLog.setUrl(request.getRequestURI());
        operationLog.setIp(getClientIp(request));

        // 记录请求参数
        try {
            Object[] args = joinPoint.getArgs();
            operationLog.setParams(objectMapper.writeValueAsString(args));
        } catch (Exception e) {
            operationLog.setParams("");
        }

        Object result = null;
        try {
            // 执行目标方法
            result = joinPoint.proceed();
            operationLog.setStatus(1); // 成功
            return result;
        } catch (Throwable e) {
            operationLog.setStatus(0); // 失败
            operationLog.setErrorMsg(e.getMessage());
            throw e;
        } finally {
            // 计算执行时长
            operationLog.setDuration(System.currentTimeMillis() - startTime);
            operationLog.setCreateTime(LocalDateTime.now());

            // 异步保存日志（避免影响主流程）
            try {
                operationLogService.record(operationLog);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
