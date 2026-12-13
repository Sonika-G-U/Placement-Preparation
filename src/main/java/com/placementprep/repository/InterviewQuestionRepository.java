package com.placementprep.repository;

import com.placementprep.model.InterviewQuestion;
import com.placementprep.model.enums.Difficulty;
import com.placementprep.model.enums.QuestionCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {

    @Query("""
        SELECT q FROM InterviewQuestion q
        LEFT JOIN FETCH q.createdBy
        WHERE (:category IS NULL OR q.category = :category)
          AND (:difficulty IS NULL OR q.difficulty = :difficulty)
          AND (:keyword IS NULL OR LOWER(q.questionText) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(COALESCE(q.companyTag, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
        ORDER BY q.createdAt DESC
        """)
    List<InterviewQuestion> searchQuestions(
            @Param("category") QuestionCategory category,
            @Param("difficulty") Difficulty difficulty,
            @Param("keyword") String keyword
    );

    long countByCategory(QuestionCategory category);
}
