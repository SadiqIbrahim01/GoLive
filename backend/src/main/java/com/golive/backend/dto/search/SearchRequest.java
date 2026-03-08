package com.golive.backend.dto.search;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchRequest {

    private String query;
    private String type; // "all", "streams", "users", "vods", "clips"
    private String category; // Filter by category (streams only)
    private String status; // Filter by status (streams only): LIVE, OFFLINE, etc.
    private Boolean isLive; // Quick filter for live streams
    private String sortBy; // "relevance", "viewers", "recent", "popular"
    private Integer page;
    private Integer size;
}