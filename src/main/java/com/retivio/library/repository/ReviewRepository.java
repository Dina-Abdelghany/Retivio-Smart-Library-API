package com.retivio.library.repository;

import com.retivio.library.model.Review;

import java.util.List;

public interface ReviewRepository {
    List<Review> findAll();
    Review save(Review review);
}
