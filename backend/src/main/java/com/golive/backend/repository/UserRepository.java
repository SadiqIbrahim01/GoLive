package com.golive.backend.repository;

import com.golive.backend.domain.user.AccountStatus;
import com.golive.backend.domain.user.User;
import com.golive.backend.domain.user.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Existing authentication methods
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findByEmailVerificationToken(String token);

    Optional<User> findByPasswordResetToken(String token);

    Optional<User> findByRefreshToken(String refreshToken);

    // Existing query methods
    List<User> findByRole(UserRole role);

    List<User> findByStatus(AccountStatus status);

    // NEW: Search methods
    @Query("SELECT u FROM User u WHERE " +
            "(LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(u.bio) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND u.status = 'ACTIVE' " +
            "ORDER BY " +
            "CASE WHEN u.role = 'STREAMER' THEN 0 ELSE 1 END, " +
            "u.followerCount DESC")
    Page<User> searchUsers(@Param("query") String query, Pageable pageable);

    @Query("SELECT u FROM User u WHERE " +
            "(LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(u.bio) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND u.status = 'ACTIVE' " +
            "AND u.role = 'STREAMER' " +
            "ORDER BY u.followerCount DESC")
    Page<User> searchStreamers(@Param("query") String query, Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u WHERE " +
            "(LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(u.bio) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND u.status = 'ACTIVE'")
    long countSearchResults(@Param("query") String query);

    // Popular streamers (by follower count)
    @Query("SELECT u FROM User u WHERE " +
            "u.role = 'STREAMER' AND " +
            "u.status = 'ACTIVE' AND " +
            "u.followerCount > 0 " +
            "ORDER BY u.followerCount DESC")
    Page<User> findPopularStreamers(Pageable pageable);

    // Recently joined streamers
    @Query("SELECT u FROM User u WHERE " +
            "u.role = 'STREAMER' AND " +
            "u.status = 'ACTIVE' " +
            "ORDER BY u.createdAt DESC")
    Page<User> findRecentStreamers(Pageable pageable);
}