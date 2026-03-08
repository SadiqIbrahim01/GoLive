package com.golive.backend.service;

import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.tag.StreamTag;
import com.golive.backend.domain.tag.Tag;
import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.dto.tag.CreateTagRequest;
import com.golive.backend.dto.tag.TagResponse;
import com.golive.backend.dto.tag.TagStatsResponse;
import com.golive.backend.repository.StreamRepository;
import com.golive.backend.repository.StreamTagRepository;
import com.golive.backend.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;
    private final StreamTagRepository streamTagRepository;
    private final StreamRepository streamRepository;
    private final AuditService auditService;

    /**
     * Create a new tag
     */
    @Transactional
    public TagResponse createTag(CreateTagRequest request) {
        // Check if tag already exists (case-insensitive)
        String tagName = request.getName().trim();

        if (tagRepository.existsByNameIgnoreCase(tagName)) {
            throw new IllegalArgumentException("Tag already exists: " + tagName);
        }

        try {
            Tag tag = Tag.builder()
                    .name(tagName)
                    .description(request.getDescription())
                    .build();

            tag = tagRepository.save(tag);

            log.info("Tag created: id={}, name={}", tag.getId(), tag.getName());

            return TagResponse.fromTag(tag);

        } catch (DataIntegrityViolationException e) {
            // Catch database unique constraint violations
            log.error("Database constraint violation when creating tag: {}", tagName, e);
            throw new IllegalArgumentException("Tag already exists: " + tagName);
        }
    }

    /**
     * Get tag by ID
     */
    @Transactional(readOnly = true)
    public TagResponse getTagById(Long tagId) {
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found"));

        return TagResponse.fromTag(tag);
    }

    /**
     * Get tag by name
     */
    @Transactional(readOnly = true)
    public TagResponse getTagByName(String name) {
        Tag tag = tagRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new RuntimeException("Tag not found: " + name));

        return TagResponse.fromTag(tag);
    }

    /**
     * Get all tags
     */
    @Transactional(readOnly = true)
    public Page<TagResponse> getAllTags(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Tag> tags = tagRepository.findAllOrderedByName(pageable);

        return tags.map(TagResponse::fromTag);
    }

    /**
     * Get trending tags (most used)
     */
    @Transactional(readOnly = true)
    public Page<TagResponse> getTrendingTags(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Tag> tags = tagRepository.findTrendingTags(pageable);

        log.info("Found {} trending tags", tags.getTotalElements());

        return tags.map(TagResponse::fromTag);
    }

    /**
     * Get popular tags with statistics
     */
    @Transactional(readOnly = true)
    public List<TagStatsResponse> getPopularTags(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Tag> tags = tagRepository.findTopTags(pageable);

        List<TagStatsResponse> stats = new ArrayList<>();
        int rank = 1;
        for (Tag tag : tags) {
            stats.add(TagStatsResponse.fromTag(tag, rank));
            rank++;
        }

        return stats;
    }

    /**
     * Search tags
     */
    @Transactional(readOnly = true)
    public Page<TagResponse> searchTags(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Tag> tags = tagRepository.searchTags(query, pageable);

        log.info("Search tags: query='{}', results={}", query, tags.getTotalElements());

        return tags.map(TagResponse::fromTag);
    }

    /**
     * Add tag to stream
     */
    @Transactional
    public MessageResponse addTagToStream(Long streamId, Long tagId) {
        Stream stream = streamRepository.findById(streamId)
                .orElseThrow(() -> new RuntimeException("Stream not found"));

        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found"));

        // Check if already tagged
        if (streamTagRepository.existsByStreamIdAndTagId(streamId, tagId)) {
            throw new IllegalArgumentException("Stream already has this tag");
        }

        // Create association
        StreamTag streamTag = StreamTag.builder()
                .stream(stream)
                .tag(tag)
                .build();

        streamTagRepository.save(streamTag);

        // Increment tag usage
        tag.incrementUsage();
        tagRepository.save(tag);

        auditService.logAction(stream.getUser().getId(), "TAG_ADDED", "Stream", streamId,
                "Tag: " + tag.getName());

        log.info("Tag added to stream: streamId={}, tagId={}, tagName={}",
                streamId, tagId, tag.getName());

        return MessageResponse.of("Tag added successfully");
    }

    /**
     * Add multiple tags to stream by names
     */
    @Transactional
    public MessageResponse addTagsToStream(Long streamId, List<String> tagNames) {
        Stream stream = streamRepository.findById(streamId)
                .orElseThrow(() -> new RuntimeException("Stream not found"));

        int addedCount = 0;

        for (String tagName : tagNames) {
            String trimmedName = tagName.trim();

            // Find or create tag
            Tag tag = tagRepository.findByNameIgnoreCase(trimmedName)
                    .orElseGet(() -> {
                        Tag newTag = Tag.builder()
                                .name(trimmedName)
                                .build();
                        return tagRepository.save(newTag);
                    });

            // Add if not already tagged
            if (!streamTagRepository.existsByStreamIdAndTagId(streamId, tag.getId())) {
                StreamTag streamTag = StreamTag.builder()
                        .stream(stream)
                        .tag(tag)
                        .build();

                streamTagRepository.save(streamTag);

                tag.incrementUsage();
                tagRepository.save(tag);

                addedCount++;
            }
        }

        auditService.logAction(stream.getUser().getId(), "TAGS_ADDED", "Stream", streamId,
                "Added " + addedCount + " tags");

        log.info("Tags added to stream: streamId={}, count={}", streamId, addedCount);

        return MessageResponse.of(addedCount + " tag(s) added successfully");
    }

    /**
     * Remove tag from stream
     */
    @Transactional
    public MessageResponse removeTagFromStream(Long streamId, Long tagId) {
        if (!streamTagRepository.existsByStreamIdAndTagId(streamId, tagId)) {
            throw new IllegalArgumentException("Stream does not have this tag");
        }

        Stream stream = streamRepository.findById(streamId)
                .orElseThrow(() -> new RuntimeException("Stream not found"));

        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found"));

        // Remove association
        streamTagRepository.deleteByStreamIdAndTagId(streamId, tagId);

        // Decrement tag usage
        tag.decrementUsage();
        tagRepository.save(tag);

        auditService.logAction(stream.getUser().getId(), "TAG_REMOVED", "Stream", streamId,
                "Tag: " + tag.getName());

        log.info("Tag removed from stream: streamId={}, tagId={}, tagName={}",
                streamId, tagId, tag.getName());

        return MessageResponse.of("Tag removed successfully");
    }

    /**
     * Get tags for a stream
     */
    @Transactional(readOnly = true)
    public List<TagResponse> getStreamTags(Long streamId) {
        List<StreamTag> streamTags = streamTagRepository.findByStreamId(streamId);

        return streamTags.stream()
                .map(st -> TagResponse.fromTag(st.getTag()))
                .collect(Collectors.toList());
    }

    /**
     * Delete tag (admin only)
     */
    @Transactional
    public MessageResponse deleteTag(Long tagId) {
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found"));

        // Remove all stream associations first
        List<StreamTag> streamTags = streamTagRepository.findByTagId(tagId);
        for (StreamTag st : streamTags) {
            streamTagRepository.delete(st);
        }

        tagRepository.delete(tag);

        log.info("Tag deleted: id={}, name={}", tagId, tag.getName());

        return MessageResponse.of("Tag deleted successfully");
    }
}