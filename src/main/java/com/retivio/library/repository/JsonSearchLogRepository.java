package com.retivio.library.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.retivio.library.model.SearchLog;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JsonSearchLogRepository implements SearchLogRepository {
    private final ObjectMapper objectMapper;
    private List<SearchLog> logs = new ArrayList<>();

    public JsonSearchLogRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        try (InputStream input = new ClassPathResource("data/search_logs.json").getInputStream()) {
            logs = objectMapper.readValue(input, new TypeReference<List<SearchLog>>() {});
        } catch (Exception exception) {
            throw new IllegalStateException("Could not load data/search_logs.json", exception);
        }
    }

    @Override
    public synchronized List<SearchLog> findAll() {
        return new ArrayList<>(logs);
    }

    @Override
    public synchronized SearchLog save(SearchLog log) {
        logs.add(log);
        return log;
    }
}
