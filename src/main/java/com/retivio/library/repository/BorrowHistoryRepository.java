package com.retivio.library.repository;

import com.retivio.library.model.BorrowRecord;

import java.util.List;

public interface BorrowHistoryRepository {
    List<BorrowRecord> findAll();
    BorrowRecord save(BorrowRecord record);
}
