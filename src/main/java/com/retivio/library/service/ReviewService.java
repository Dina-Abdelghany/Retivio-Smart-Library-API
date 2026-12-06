package com.retivio.library.service;

import com.retivio.library.dto.request.CreateReviewRequest;
import com.retivio.library.model.Review;
import com.retivio.library.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public Review addReview(CreateReviewRequest request) {
        Review review = new Review();
        review.setId("r-" + UUID.randomUUID());
        review.setUserId(request.userId());
        review.setIsbn(request.isbn());
        review.setRating(request.rating());
        review.setTimestamp(System.currentTimeMillis());
        return reviewRepository.save(review);
    }
}
