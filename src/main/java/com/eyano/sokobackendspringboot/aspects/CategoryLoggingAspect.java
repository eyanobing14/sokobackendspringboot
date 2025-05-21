package com.eyano.sokobackendspringboot.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class CategoryLoggingAspect {
    private static final Logger logger = LoggerFactory.getLogger(CategoryLoggingAspect.class);

    // Pointcut pour toutes les méthodes publiques dans CategoryController
    @Pointcut("execution(public * com.eyano.sokobackendspringboot.controllers.CategoryController.*(..))")
    public void categoryControllerMethods() {}

    // Pointcut pour toutes les méthodes publiques dans CategoryService
    @Pointcut("execution(public * com.eyano.sokobackendspringboot.services.CategoryService.*(..))")
    public void categoryServiceMethods() {}

    // Advice Before pour journaliser l'entrée des méthodes
    @Before("categoryControllerMethods() || categoryServiceMethods()")
    public void logMethodEntry(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().toShortString();
        Object[] args = joinPoint.getArgs();
        logger.info("Entering method: {} with arguments: {}", methodName, args);
    }

    // Advice Around pour journaliser le résultat et le temps d'exécution
    @Around("categoryControllerMethods() || categoryServiceMethods()")
    public Object logMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            logger.info("Method {} executed in {} ms with result: {}", methodName, executionTime, result);
            return result;
        } catch (Throwable throwable) {
            logger.error("Exception in method {}: {}", methodName, throwable.getMessage());
            throw throwable;
        }
    }

    // Advice AfterThrowing pour journaliser les exceptions
    @AfterThrowing(pointcut = "categoryControllerMethods() || categoryServiceMethods()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        String methodName = joinPoint.getSignature().toShortString();
        logger.error("Exception thrown in method {}: {}", methodName, exception.getMessage());
    }
}