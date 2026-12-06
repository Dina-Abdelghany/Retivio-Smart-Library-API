package com.retivio.library.controller;

import com.retivio.library.dto.request.CreateBorrowRecordRequest;
import com.retivio.library.model.BorrowRecord;
import com.retivio.library.service.BorrowHistoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrow_history")
public class BorrowHistoryController {
    private final BorrowHistoryService historyService;

    public BorrowHistoryController(BorrowHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public ResponseEntity<List<BorrowRecord>> getAllHistory() {
        return ResponseEntity.ok(historyService.getAllHistory());
    }

    @PostMapping
    public ResponseEntity<BorrowRecord> addRecord(@Valid @RequestBody CreateBorrowRecordRequest request) {
        return ResponseEntity.status(201).body(historyService.addRecord(request));
    }
}
