package com.placementprep.repository;

import com.placementprep.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    @Query("""
        SELECT f FROM Feedback f
        JOIN FETCH f.user
        LEFT JOIN FETCH f.experience e
        LEFT JOIN FETCH e.company
        ORDER BY f.createdAt DESC
        """)
    List<Feedback> findAllWithDetails();

    @Query("""
        SELECT f FROM Feedback f
        JOIN FETCH f.user
        WHERE f.experience.id = :experienceId
        ORDER BY f.createdAt DESC
        """)
    List<Feedback> findByExperienceIdWithUser(@Param("experienceId") Long experienceId);
}
