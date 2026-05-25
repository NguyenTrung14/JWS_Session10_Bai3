package com.example.demo.jws_session10_bai3.aspect;

import jakarta.persistence.LockTimeoutException;
import java.util.NoSuchElementException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class InventoryPerformanceAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(InventoryPerformanceAspect.class);
    private static final long SLOW_METHOD_THRESHOLD_MS = 500L;

    @Around("execution(* com.example.demo.jws_session10_bai3.service.InventoryService.*(..))")
    public Object logPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();

        try {
            Object result = joinPoint.proceed();
            long elapsedTime = System.currentTimeMillis() - startTime;
            LOGGER.info("Hàm {} chạy mất {} ms.", methodName, elapsedTime);
            logPerformanceAlertIfNeeded(methodName, elapsedTime);
            return result;
        } catch (Throwable throwable) {
            long elapsedTime = System.currentTimeMillis() - startTime;
            logException(methodName, elapsedTime, throwable);
            logPerformanceAlertIfNeeded(methodName, elapsedTime);
            throw throwable;
        }
    }

    private void logPerformanceAlertIfNeeded(String methodName, long elapsedTime) {
        if (elapsedTime > SLOW_METHOD_THRESHOLD_MS) {
            LOGGER.warn("[Performance Alert] Hàm {} quá chậm ({} ms).", methodName, elapsedTime);
        }
    }

    private void logException(String methodName, long elapsedTime, Throwable throwable) {
        if (throwable instanceof DataAccessException || throwable instanceof LockTimeoutException) {
            LOGGER.error(
                    "Lỗi hệ thống tại hàm {} sau {} ms: {}",
                    methodName,
                    elapsedTime,
                    throwable.getMessage(),
                    throwable
            );
            return;
        }

        if (throwable instanceof IllegalArgumentException || throwable instanceof NoSuchElementException) {
            LOGGER.warn(
                    "Lỗi nghiệp vụ tại hàm {} sau {} ms: {}",
                    methodName,
                    elapsedTime,
                    throwable.getMessage()
            );
            return;
        }

        LOGGER.error(
                "Lỗi hệ thống không xác định tại hàm {} sau {} ms: {}",
                methodName,
                elapsedTime,
                throwable.getMessage(),
                throwable
        );
    }
}
