package com.golive.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StreamKeyResponse {

    private String streamKey;
    private String ingestUrl;
    private String warning;

    public static StreamKeyResponse of(String streamKey) {
        return StreamKeyResponse.builder()
                .streamKey(streamKey)
                .ingestUrl("rtmp://localhost:1935/live/" + streamKey)
                .warning("Keep this key secret! Anyone with this key can stream to your channel.")
                .build();
    }
}