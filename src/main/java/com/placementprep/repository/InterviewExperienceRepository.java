package com.placementprep.repository;

import com.placementprep.model.InterviewExperience;
import com.placementprep.model.enums.Difficulty;
import com.placementprep.model.enums.FinalResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface InterviewExperienceRepository extends JpaRepository<InterviewExperience, Long> {

    @Query("""
        SELECT e FROM InterviewExperience e
        JOIN FETCH e.user
        JOIN FETCH e.company
        ORDER BY e.createdAt DESC
        """)
    List<InterviewExperience> findAllWithDetails();

    @Query("""
        SELECT e FROM InterviewExperience e
        JOIN FETCH e.user
        JOIN FETCH e.company
        WHERE e.id = :id
        """)
    Optional<InterviewExperience> findByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT e FROM InterviewExperience e
        JOIN FETCH e.user u
        JOIN FETCH e.company
        WHERE u.id = :userId
        ORDER BY e.createdAt DESC
        """)
    List<InterviewExperience> findByUserIdWithDetails(@Param("userId") Long userId);

    @Query("""
        SELECT e FROM InterviewExperience e
        JOIN FETCH e.user
        JOIN FETCH e.company c
        WHERE (:companyId IS NULL OR c.id = :companyId)
          AND (:companyName IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :companyName, '%')))
          AND (:jobRole IS NULL OR LOWER(e.jobRole) LIKE LOWER(CONCAT('%', :jobRole, '%')))
          AND (:difficulty IS NULL OR e.difficulty = :difficulty)
          AND (:finalResult IS NULL OR e.finalResult = :finalResult)
        ORDER BY e.createdAt DESC
        """)
    List<InterviewExperience> searchExperiences(
            @Param("companyId") Long companyId,
            @Param("companyName") String companyName,
            @Param("jobRole") String jobRole,
            @Param("difficulty") Difficulty difficulty,
            @Param("finalResult") FinalResult finalResult
    );

    long countByCompanyId(Long companyId);
}
