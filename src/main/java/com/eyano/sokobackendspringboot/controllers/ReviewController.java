package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.entities.Product;
import com.eyano.sokobackendspringboot.entities.Review;
import com.eyano.sokobackendspringboot.entities.User;
import com.eyano.sokobackendspringboot.repositories.ProductRepository;
import com.eyano.sokobackendspringboot.repositories.ReviewRepository;
import com.eyano.sokobackendspringboot.security.CurrentUserService;
import com.eyano.sokobackendspringboot.services.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final CurrentUserService currentUserService;

    public ReviewController(ReviewRepository reviewRepository,
                            ProductRepository productRepository,
                            ProductService productService,
                            CurrentUserService currentUserService) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.productService = productService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/product/{productId}")
    public List<Review> getReviewsByProduct(@PathVariable UUID productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    @GetMapping("/product/{productId}/rating")
    public Map<String, Object> getProductRating(@PathVariable UUID productId) {
        List<Review> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        double average = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("average", average);
        result.put("count", reviews.size());
        return result;
    }

    @PostMapping
    public ResponseEntity<?> createReview(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        User user = currentUserService.requireUser(request);
        UUID productId = parseUuid(body.get("productId"), "Produit invalide");
        int rating = parseInt(body.get("rating"), 0);
        String comment = body.get("comment") == null ? "" : body.get("comment").toString().trim();

        if (rating < 1 || rating > 5) {
            return error(HttpStatus.BAD_REQUEST, "La note doit être entre 1 et 5");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));

        if (reviewRepository.findByProductIdAndUserId(productId, user.getId()).isPresent()) {
            return error(HttpStatus.CONFLICT, "You have already reviewed this product");
        }

        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(rating)
                .comment(comment)
                .build();
        review = reviewRepository.save(review);
        productService.recalculateRating(productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(review);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReview(@PathVariable UUID id, HttpServletRequest request) {
        User user = currentUserService.requireUser(request);
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Avis introuvable"));

        boolean isOwner = review.getUser() != null && review.getUser().getId().equals(user.getId());
        boolean isAdmin = user.getRoles() != null && user.getRoles().contains("ADMIN");
        if (!isOwner && !isAdmin) {
            return error(HttpStatus.FORBIDDEN, "Action non autorisée");
        }

        UUID productId = review.getProduct().getId();
        reviewRepository.delete(review);
        productService.recalculateRating(productId);
        return ResponseEntity.noContent().build();
    }

    private UUID parseUuid(Object value, String message) {
        try {
            return UUID.fromString(value == null ? "" : value.toString());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private int parseInt(Object value, int fallback) {
        try {
            return value == null ? fallback : Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
