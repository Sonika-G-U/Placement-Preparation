package com.placementprep.repository;

import com.placementprep.model.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    @Query("""
        SELECT b FROM Bookmark b
        JOIN FETCH b.experience e
        JOIN FETCH e.company
        JOIN FETCH e.user
        WHERE b.user.id = :userId
        ORDER BY b.createdAt DESC
        """)
    List<Bookmark> findByUserIdWithExperience(@Param("userId") Long userId);

    Optional<Bookmark> findByUserIdAndExperienceId(Long userId, Long experienceId);

    boolean existsByUserIdAndExperienceId(Long userId, Long experienceId);

    @Query("SELECT b.experience.id FROM Bookmark b WHERE b.user.id = :userId")
    List<Long> findBookmarkedExperienceIdsByUserId(@Param("userId") Long userId);

    long countByUserId(Long userId);
}
