package com.golive.backend.dto.tag;

import com.golive.backend.domain.tag.Tag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TagStatsResponse {

    private Long id;
    private String name;
    private String description;
    private Integer usageCount;
    private Integer rank; // 1 = most popular, 2 = second most popular, etc.

    public static TagStatsResponse fromTag(Tag tag, Integer rank) {
        return TagStatsResponse.builder()
                .id(tag.getId())
                .name(tag.getName())
                .description(tag.getDescription())
                .usageCount(tag.getUsageCount())
                .rank(rank)
                .build();
    }
}