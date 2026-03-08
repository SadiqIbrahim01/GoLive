package com.golive.backend.controller;

import com.golive.backend.dto.search.SearchRequest;
import com.golive.backend.dto.search.SearchResponse;
import com.golive.backend.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Slf4j
@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<SearchResponse> search(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "type", required = false, defaultValue = "all") String type,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "isLive", required = false) Boolean isLive,
            @RequestParam(name = "sortBy", required = false) String sortBy,
            @RequestParam(name = "page", required = false, defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Search request: query='{}', type='{}', page={}, size={}", query, type, page, size);

        SearchRequest request = SearchRequest.builder()
                .query(query)
                .type(type)
                .category(category)
                .isLive(isLive)
                .sortBy(sortBy)
                .page(page)
                .size(size)
                .build();

        SearchResponse response = searchService.search(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/streams")
    public ResponseEntity<SearchResponse> searchStreams(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "isLive", required = false) Boolean isLive,
            @RequestParam(name = "sortBy", required = false, defaultValue = "relevance") String sortBy,
            @RequestParam(name = "page", required = false, defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Stream search: query='{}', isLive={}, page={}, size={}", query, isLive, page, size);

        SearchRequest request = SearchRequest.builder()
                .query(query)
                .type("streams")
                .category(category)
                .isLive(isLive)
                .sortBy(sortBy)
                .page(page)
                .size(size)
                .build();

        SearchResponse response = searchService.search(request);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/users")
    public ResponseEntity<SearchResponse> searchUsers(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "page", required = false, defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("User search: query='{}', page={}, size={}", query, page, size);

        SearchRequest request = SearchRequest.builder()
                .query(query)
                .type("users")
                .page(page)
                .size(size)
                .build();

        SearchResponse response = searchService.search(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/suggestions")
    public ResponseEntity<SearchResponse> getSuggestions(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "limit", required = false, defaultValue = "10") @Min(1) @Max(20) Integer limit
    ) {
        log.info("Suggestions request: query='{}', limit={}", query, limit);

        SearchResponse response = searchService.getSuggestions(query, limit);

        return ResponseEntity.ok(response);
    }
}