package com.retivio.library.controller;

import com.retivio.library.service.AiRecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
    private final AiRecommendationService aiService;

    public RecommendationController(AiRecommendationService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Object> getRecommendations(
            @PathVariable String userId,
            @RequestParam(required = false) String searchText,
            @RequestParam(required = false) String localIsbns) {
        return ResponseEntity.ok(aiService.getRecommendationsForUser(userId, searchText, localIsbns));
    }
}
