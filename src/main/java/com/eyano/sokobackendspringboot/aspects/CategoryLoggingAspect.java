package com.eyano.sokobackendspringboot.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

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
        // Éviter toString() sur les arguments en journalisant leur type ou leur présence
        String argsInfo = args == null || args.length == 0 ? "no arguments" : args.length + " argument(s)";
        logger.info("Entering method: {} with {}", methodName, argsInfo);
    }

    // Advice Around pour journaliser le résultat et le temps d'exécution
    @Around("categoryControllerMethods() || categoryServiceMethods()")
    public Object logMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            // Journaliser le type ou la présence du résultat au lieu de toString()
            String resultInfo = result == null ? "null" : result instanceof List ?
                    "List of size " + ((List<?>) result).size() :
                    "Object of type " + result.getClass().getSimpleName();
            logger.info("Method {} executed in {} ms with result: {}", methodName, executionTime, resultInfo);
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