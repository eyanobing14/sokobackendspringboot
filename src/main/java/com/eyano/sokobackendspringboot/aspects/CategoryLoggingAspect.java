package com.eyano.sokobackendspringboot.aspects;

import com.eyano.sokobackendspringboot.exceptions.ResourceNotFoundException;
import org.apache.coyote.BadRequestException;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Aspect
@Component
public class CategoryLoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(CategoryLoggingAspect.class);
    private static final long SLOW_THRESHOLD_MS = 500; // Seuil pour les méthodes lentes

    // Pointcut pour toutes les méthodes publiques du CategoryController
    @Pointcut("execution(public * com.eyano.sokobackendspringboot.controllers.CategoryController.*(..))")
    public void categoryControllerMethods() {}

    // Pointcut pour les appels aux méthodes de CategoryService depuis CategoryController
    @Pointcut("call(* com.eyano.sokobackendspringboot.services.CategoryService.*(..)) && within(com.eyano.sokobackendspringboot.controllers.CategoryController)")
    public void categoryServiceCalls() {}

    // Journalisation avant l'exécution des méthodes du CategoryController
    @Before("categoryControllerMethods()")
    public void logControllerMethodEntry(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        StringBuilder params = new StringBuilder();

        switch (methodName) {
            case "getAllCategories":
                params.append("categoryId=").append(args.length > 0 && args[0] != null ? args[0] : "null");
                logger.info("Appel de CategoryController.getAllCategories avec paramètres : {}", params);
                break;
            case "getCategoryById":
                params.append("id=").append(args.length > 0 && args[0] != null ? args[0] : "null");
                logger.info("Appel de CategoryController.getCategoryById avec paramètres : {}", params);
                break;
            case "createCategory":
                params.append("categoryDto=").append(args.length > 0 && args[0] != null ?
                        String.format("CategoryDto[id=%s, name=%s]",
                                getCategoryDtoField(args[0], "id"), getCategoryDtoField(args[0], "name")) : "null");
                logger.info("Appel de CategoryController.createCategory avec paramètres : {}", params);
                break;
            case "updateCategory":
                params.append("categoryDto=").append(args.length > 0 && args[0] != null ?
                        String.format("CategoryDto[id=%s, name=%s]",
                                getCategoryDtoField(args[0], "id"), getCategoryDtoField(args[0], "name")) : "null");
                logger.info("Appel de CategoryController.updateCategory avec paramètres : {}", params);
                break;
            case "updateCategoryById":
                params.append("id=").append(args.length > 0 && args[0] != null ? args[0] : "null")
                        .append(", categoryDto=").append(args.length > 1 && args[1] != null ?
                                String.format("CategoryDto[id=%s, name=%s]",
                                        getCategoryDtoField(args[1], "id"), getCategoryDtoField(args[1], "name")) : "null");
                logger.info("Appel de CategoryController.updateCategoryById avec paramètres : {}", params);
                break;
            case "deleteCategory":
                params.append("id=").append(args.length > 0 && args[0] != null ? args[0] : "null");
                logger.info("Appel de CategoryController.deleteCategory avec paramètres : {}", params);
                break;
            default:
                params.append(Arrays.toString(args));
                logger.info("Appel de CategoryController.{} avec paramètres : {}", methodName, params);
        }
    }

    // Journalisation avant les appels aux méthodes de CategoryService
    @Before("categoryServiceCalls()")
    public void logServiceMethodCall(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        StringBuilder params = new StringBuilder();

        switch (methodName) {
            case "getAllCategories":
                params.append("categoryId=").append(args.length > 0 && args[0] != null ? args[0] : "null");
                logger.info("Appel de CategoryService.getAllCategories avec paramètres : {}", params);
                break;
            case "getCategoryById":
                params.append("id=").append(args.length > 0 && args[0] != null ? args[0] : "null");
                logger.info("Appel de CategoryService.getCategoryById avec paramètres : {}", params);
                break;
            case "addCategory":
                params.append("categoryDto=").append(args.length > 0 && args[0] != null ?
                        String.format("CategoryDto[id=%s, name=%s]",
                                getCategoryDtoField(args[0], "id"), getCategoryDtoField(args[0], "name")) : "null");
                logger.info("Appel de CategoryService.addCategory avec paramètres : {}", params);
                break;
            case "updateCategory":
                params.append("categoryDto=").append(args.length > 0 && args[0] != null ?
                        String.format("CategoryDto[id=%s, name=%s]",
                                getCategoryDtoField(args[0], "id"), getCategoryDtoField(args[0], "name")) : "null");
                logger.info("Appel de CategoryService.updateCategory avec paramètres : {}", params);
                break;
            case "deleteCategory":
                params.append("id=").append(args.length > 0 && args[0] != null ? args[0] : "null");
                logger.info("Appel de CategoryService.deleteCategory avec paramètres : {}", params);
                break;
            default:
                params.append(Arrays.toString(args));
                logger.info("Appel de CategoryService.{} avec paramètres : {}", methodName, params);
        }
    }

    // Journalisation après l'exécution réussie des méthodes du CategoryController
    @AfterReturning(pointcut = "categoryControllerMethods()", returning = "result")
    public void logControllerMethodExit(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String resultSummary = result instanceof ResponseEntity ?
                ((ResponseEntity<?>) result).getStatusCode().toString() : result != null ?
                result.getClass().getSimpleName() : "null";
        logger.info("Sortie de CategoryController.{} avec statut : {}", methodName, resultSummary);
    }

    // Mesure du temps d'exécution des méthodes du CategoryController
    @Around("categoryControllerMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.nanoTime();
        Object result = joinPoint.proceed();
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000; // Conversion en millisecondes
        String methodName = joinPoint.getSignature().getName();
        if (durationMs > SLOW_THRESHOLD_MS) {
            logger.warn("CategoryController.{} exécutée lentement en {} ms (seuil : {} ms)", methodName, durationMs, SLOW_THRESHOLD_MS);
        } else {
            logger.info("CategoryController.{} exécutée en {} ms", methodName, durationMs);
        }
        return result;
    }

    // Gestion des exceptions pour les méthodes du CategoryController
    @Around("categoryControllerMethods()")
    public Object handleExceptions(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            return joinPoint.proceed();
        } catch (Exception e) {
            String methodName = joinPoint.getSignature().getName();
            logger.error("Erreur dans CategoryController.{} : {}", methodName, e.getMessage(), e);

            // Construire une réponse d'erreur standardisée
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("erreur", e.getMessage());
            errorResponse.put("horodatage", LocalDateTime.now().toString());
            HttpStatus status;

            if (e instanceof ResourceNotFoundException) {
                status = HttpStatus.NOT_FOUND;
                errorResponse.put("code", "RESSOURCE_NON_TROUVEE");
            } else if (e instanceof IllegalArgumentException) {
                status = HttpStatus.BAD_REQUEST;
                errorResponse.put("code", "REQUETE_INVALIDE");
            } else if (e instanceof BadRequestException) {
                status = HttpStatus.BAD_REQUEST;
                errorResponse.put("code", "REQUETE_INVALIDE");
            } else if (e.getMessage() != null && StringUtils.containsIgnoreCase(e.getMessage(), "Concurrent modification detected")) {
                status = HttpStatus.CONFLICT;
                errorResponse.put("code", "MODIFICATION_CONCURRENTE");
            } else {
                status = HttpStatus.INTERNAL_SERVER_ERROR;
                errorResponse.put("code", "ERREUR_SERVEUR");
            }

            return new ResponseEntity<>(errorResponse, status);
        }
    }

    // Méthode utilitaire pour extraire les champs du CategoryDto de manière sécurisée
    private String getCategoryDtoField(Object dto, String field) {
        if (dto == null) {
            return "null";
        }
        try {
            // Supposons que CategoryDto a des getters comme getId() et getName()
            if ("id".equals(field)) {
                return String.valueOf(dto.getClass().getMethod("getId").invoke(dto));
            } else if ("name".equals(field)) {
                return String.valueOf(dto.getClass().getMethod("getName").invoke(dto));
            }
        } catch (Exception e) {
            logger.warn("Impossible d'accéder au champ {} du CategoryDto : {}", field, e.getMessage());
        }
        return "unknown";
    }
}