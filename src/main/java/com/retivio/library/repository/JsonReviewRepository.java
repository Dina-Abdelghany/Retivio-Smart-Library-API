package com.retivio.library.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.retivio.library.model.Review;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JsonReviewRepository implements ReviewRepository {
    private final ObjectMapper objectMapper;
    private List<Review> reviews = new ArrayList<>();

    public JsonReviewRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        try (InputStream input = new ClassPathResource("data/reviews.json").getInputStream()) {
            byte[] contents = input.readAllBytes();
            reviews = contents.length == 0
                    ? new ArrayList<>()
                    : objectMapper.readValue(contents, new TypeReference<List<Review>>() {});
        } catch (Exception exception) {
            throw new IllegalStateException("Could not load data/reviews.json", exception);
        }
    }

    @Override
    public synchronized List<Review> findAll() {
        return new ArrayList<>(reviews);
    }

    @Override
    public synchronized Review save(Review review) {
        reviews.add(review);
        return review;
    }
}
