package com.retivio.library.controller;

import com.retivio.library.model.SearchLog;
import com.retivio.library.service.SearchLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search_logs")
public class SearchLogController {
    private final SearchLogService logService;

    public SearchLogController(SearchLogService logService) {
        this.logService = logService;
    }

    @PostMapping
    public ResponseEntity<SearchLog> logSearch(@RequestBody SearchLog log) {
        if (log == null || ((log.getSearchTerm() == null || log.getSearchTerm().isBlank())
                && (log.getQuery() == null || log.getQuery().isBlank()))) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.status(201).body(logService.logSearch(log));
    }
}
