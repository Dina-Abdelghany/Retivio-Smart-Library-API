package com.retivio.library.controller;

import com.retivio.library.dto.request.CreateReviewRequest;
import com.retivio.library.model.Review;
import com.retivio.library.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    @PostMapping
    public ResponseEntity<Review> addReview(@Valid @RequestBody CreateReviewRequest request) {
        return ResponseEntity.status(201).body(reviewService.addReview(request));
    }
}
