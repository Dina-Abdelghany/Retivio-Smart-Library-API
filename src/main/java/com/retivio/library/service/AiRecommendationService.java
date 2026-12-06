package com.retivio.library.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.retivio.library.exception.UpstreamServiceException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class AiRecommendationService {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public AiRecommendationService(
            RestTemplate restTemplate,
            @Value("${retivio.recommendations.base-url:http://localhost:8001}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public Object getRecommendationsForUser(String userId, String searchText, String localIsbns) {
        var uriBuilder = UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment("recommendations", userId);
        if (searchText != null && !searchText.isBlank()) {
            uriBuilder.queryParam("searchText", searchText);
        }
        if (localIsbns != null && !localIsbns.isBlank()) {
            uriBuilder.queryParam("localIsbns", localIsbns);
        }

        try {
            return restTemplate.getForObject(uriBuilder.build().encode().toUri(), Object.class);
        } catch (RestClientException exception) {
            throw new UpstreamServiceException("Recommendation service is unavailable", exception);
        }
    }
}
