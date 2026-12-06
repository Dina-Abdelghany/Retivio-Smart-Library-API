package com.retivio.library.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.retivio.library.model.BorrowRecord;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JsonBorrowHistoryRepository implements BorrowHistoryRepository {
    private final ObjectMapper objectMapper;
    private List<BorrowRecord> history = new ArrayList<>();

    public JsonBorrowHistoryRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        try (InputStream input = new ClassPathResource("data/borrow_history.json").getInputStream()) {
            history = objectMapper.readValue(input, new TypeReference<List<BorrowRecord>>() {});
        } catch (Exception exception) {
            throw new IllegalStateException("Could not load data/borrow_history.json", exception);
        }
    }

    @Override
    public synchronized List<BorrowRecord> findAll() {
        return new ArrayList<>(history);
    }

    @Override
    public synchronized BorrowRecord save(BorrowRecord record) {
        history.add(record);
        return record;
    }
}
