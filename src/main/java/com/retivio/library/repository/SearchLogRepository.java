package com.retivio.library.repository;

import com.retivio.library.model.SearchLog;

import java.util.List;

public interface SearchLogRepository {
    List<SearchLog> findAll();
    SearchLog save(SearchLog log);
}
