package com.golive.backend.dto.discovery;

import com.golive.backend.domain.stream.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryStatsResponse {

    private Long id;
    private String name;
    private String description;
    private String iconUrl;
    private Integer liveStreamCount;
    private Integer rank; // 1 = most popular, 2 = second most popular, etc.

    public static CategoryStatsResponse fromCategory(Category category, Integer rank) {
        return CategoryStatsResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .iconUrl(category.getIconUrl())
                .liveStreamCount(category.getStreamCount())
                .rank(rank)
                .build();
    }
}