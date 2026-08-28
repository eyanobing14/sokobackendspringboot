package com.eyano.sokobackendspringboot.aspects;

import com.eyano.sokobackendspringboot.dto.ProductDto;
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
public class ProductControllerAspects {

    private static final Logger logger = LoggerFactory.getLogger(ProductControllerAspects.class);
    private static final long SLOW_THRESHOLD_MS = 500; // Seuil pour les méthodes lentes

    // Pointcut pour toutes les méthodes publiques du ProductController
    @Pointcut("execution(public * com.eyano.sokobackendspringboot.controllers.ProductController.*(..))")
    public void productControllerMethods() {}

    // Journalisation avant l'exécution des méthodes avec noms explicites
    @Before("productControllerMethods()")
    public void logMethodEntry(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        StringBuilder params = new StringBuilder();

        switch (methodName) {
            case "getAllProducts":
                params.append("categoryId=").append(args[0] != null ? args[0] : "null")
                        .append(", typeId=").append(args[1] != null ? args[1] : "null")
                        .append(", slug=").append(args[2] != null ? args[2] : "null");
                logger.info("Appel de getAllProducts avec paramètres : {}", params);
                break;
            case "getProductBySlug":
                params.append("slug=").append(args[0] != null ? args[0] : "null");
                logger.info("Appel de getProductBySlug avec paramètres : {}", params);
                break;
            case "getProductById":
                params.append("id=").append(args[0] != null ? args[0] : "null");
                logger.info("Appel de getProductById avec paramètres : {}", params);
                break;
            case "createProduct":
                ProductDto createDto = (ProductDto) args[0];
                params.append("productDto=").append(createDto != null ?
                        String.format("ProductDto[id=%s, slug=%s, name=%s]",
                                createDto.getId(), createDto.getSlug(), createDto.getName()) : "null");
                logger.info("Appel de createProduct avec paramètres : {}", params);
                break;
            case "updateProduct":
                ProductDto updateDto = (ProductDto) args[0];
                params.append("productDto=").append(updateDto != null ?
                        String.format("ProductDto[id=%s, slug=%s, name=%s]",
                                updateDto.getId(), updateDto.getSlug(), updateDto.getName()) : "null");
                logger.info("Appel de updateProduct avec paramètres : {}", params);
                break;
            case "updateProductById":
                params.append("id=").append(args[0] != null ? args[0] : "null")
                        .append(", productDto=").append(args[1] != null ?
                                String.format("ProductDto[id=%s, slug=%s, name=%s]",
                                        ((ProductDto) args[1]).getId(), ((ProductDto) args[1]).getSlug(),
                                        ((ProductDto) args[1]).getName()) : "null");
                logger.info("Appel de updateProductById avec paramètres : {}", params);
                break;
            case "deleteProduct":
                params.append("id=").append(args[0] != null ? args[0] : "null");
                logger.info("Appel de deleteProduct avec paramètres : {}", params);
                break;
            default:
                params.append(Arrays.toString(args));
                logger.info("Appel de la méthode {} avec paramètres : {}", methodName, params);
        }
    }

    // Journalisation après l'exécution réussie
    @AfterReturning(pointcut = "productControllerMethods()", returning = "result")
    public void logMethodExit(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String resultSummary = result instanceof ResponseEntity ?
                ((ResponseEntity<?>) result).getStatusCode().toString() : result.toString();
        logger.info("Sortie de {} avec statut : {}", methodName, resultSummary);
    }

    // Mesure du temps d'exécution
    @Around("productControllerMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.nanoTime();
        Object result = joinPoint.proceed();
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000; // Conversion en millisecondes
        String methodName = joinPoint.getSignature().getName();
        if (durationMs > SLOW_THRESHOLD_MS) {
            logger.warn("{} exécutée lentement en {} ms (seuil : {} ms)", methodName, durationMs, SLOW_THRESHOLD_MS);
        } else {
            logger.info("{} exécutée en {} ms", methodName, durationMs);
        }
        return result;
    }

    // Gestion des exceptions
    @Around("productControllerMethods()")
    public Object handleExceptions(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            return joinPoint.proceed();
        } catch (Exception e) {
            String methodName = joinPoint.getSignature().getName();
            logger.error("Erreur dans {} : {}", methodName, e.getMessage(), e);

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
}