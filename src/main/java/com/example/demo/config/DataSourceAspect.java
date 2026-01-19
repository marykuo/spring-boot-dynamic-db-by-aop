package com.example.demo.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * AOP Proxy
 */
@Aspect
@Component
@Order(-1) // ensure executing before @Transactional
@Slf4j
public class DataSourceAspect {

    /**
     * Around advice for methods annotated with @DataSource
     */
    @Around("@annotation(ds)")
    public Object aroundMethod(ProceedingJoinPoint point, DataSource ds) throws Throwable {
        return execute(point, ds);
    }

    /**
     * Around advice for classes annotated with @DataSource
     */
    @Around("@within(ds) && !@annotation(com.example.demo.config.DataSource)")
    public Object aroundClass(ProceedingJoinPoint point, DataSource ds) throws Throwable {
        return execute(point, ds);
    }

    private Object execute(ProceedingJoinPoint point, DataSource dataSource) throws Throwable {
        if (dataSource == null) {
            return point.proceed();
        }

        String originalDb = DbContextHolder.get();
        String targetDb = dataSource.value();
        log.info("Switching DataSource from [{}] to [{}] in Method [{}]", originalDb, targetDb, point.getSignature());
        DbContextHolder.set(targetDb);
        try {
            return point.proceed();
        } finally {
            if (originalDb == null) DbContextHolder.clear();
            else DbContextHolder.set(originalDb);
        }
    }
}
