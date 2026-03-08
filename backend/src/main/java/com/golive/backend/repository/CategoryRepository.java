package com.golive.backend.repository;

import com.golive.backend.domain.stream.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {


    Optional<Category> findByName(String name);

    List<Category> findAllByOrderByNameAsc();

    @Modifying
    @Query("UPDATE Category c SET c.streamCount = c.streamCount + 1 WHERE c.id = :categoryId")
    void incrementStreamCount(@Param("categoryId") Long categoryId);

    @Modifying
    @Query("UPDATE Category c SET c.streamCount = c.streamCount - 1 WHERE c.id = :categoryId AND c.streamCount > 0")
    void decrementStreamCount(@Param("categoryId") Long categoryId);

    @Query("SELECT c FROM Category c WHERE c.streamCount > 0 ORDER BY c.streamCount DESC")
    List<Category> findCategoriesWithActiveStreams();

    @Query("SELECT c FROM Category c WHERE c.streamCount > 0 ORDER BY c.streamCount DESC")
    List<Category> findTopCategories(@Param("limit") int limit);

    @Query("SELECT COALESCE(SUM(c.streamCount), 0) FROM Category c")
    Long getTotalLiveStreams();

    @Query("SELECT c FROM Category c ORDER BY c.streamCount DESC")
    Optional<Category> findMostPopularCategory();

    @Query("SELECT c FROM Category c ORDER BY c.streamCount DESC, c.name ASC")
    List<Category> findAllOrderedByPopularity();
}