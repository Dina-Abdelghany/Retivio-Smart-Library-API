package com.retivio.library.service;

import com.retivio.library.model.SearchLog;
import com.retivio.library.repository.SearchLogRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class SearchLogService {
    private final SearchLogRepository logRepository;

    public SearchLogService(SearchLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public SearchLog logSearch(SearchLog log) {
        log.setId("log-" + UUID.randomUUID());
        log.setTimestamp(Instant.now().toString());

        String effectiveQuery = log.getQuery() != null && !log.getQuery().isBlank()
                ? log.getQuery().trim()
                : log.getSearchTerm().trim();
        log.setSearchTerm(effectiveQuery);
        log.setQuery(effectiveQuery);

        if (log.getUserId() == null || log.getUserId().isBlank()) {
            log.setUserId("anonymous");
        }

        return logRepository.save(log);
    }
}
