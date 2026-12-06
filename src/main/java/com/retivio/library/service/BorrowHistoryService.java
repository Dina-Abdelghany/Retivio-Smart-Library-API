package com.retivio.library.service;

import com.retivio.library.dto.request.CreateBorrowRecordRequest;
import com.retivio.library.model.BorrowRecord;
import com.retivio.library.repository.BorrowHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class BorrowHistoryService {
    private final BorrowHistoryRepository historyRepository;

    public BorrowHistoryService(BorrowHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public List<BorrowRecord> getAllHistory() {
        return historyRepository.findAll();
    }

    public BorrowRecord addRecord(CreateBorrowRecordRequest request) {
        BorrowRecord record = new BorrowRecord();
        record.setId("borrow-" + UUID.randomUUID());
        record.setUserId(request.userId());
        record.setIsbn(request.isbn());
        record.setBorrowDate(Instant.now().toString());
        record.setRating(request.rating());
        record.setStatus(request.status() == null || request.status().isBlank()
                ? (request.rating() != null ? "rated" : "active")
                : request.status());
        return historyRepository.save(record);
    }
}
