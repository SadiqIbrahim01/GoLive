package com.golive.backend.dto.search;

import com.golive.backend.dto.response.StreamResponse;
import com.golive.backend.dto.response.UserResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse {

    private String query;
    private String type;
    private Long totalResults;
    private Integer page;
    private Integer size;
    private Integer totalPages;

    // Results by type
    private List<com.golive.backend.dto.response.StreamResponse> streams;
    private List<com.golive.backend.dto.response.UserResponse> users;
    // Future: VODs, Clips

    // Metadata
    private Long streamCount;
    private Long userCount;
    private Long vodCount;
    private Long clipCount;

    private Long searchTimeMs;
}