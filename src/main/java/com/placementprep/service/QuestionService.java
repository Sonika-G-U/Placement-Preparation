package com.placementprep.service;

import com.placementprep.dto.QuestionDto;
import com.placementprep.dto.QuestionRequest;
import com.placementprep.exception.ResourceNotFoundException;
import com.placementprep.model.InterviewQuestion;
import com.placementprep.model.User;
import com.placementprep.model.enums.Difficulty;
import com.placementprep.model.enums.QuestionCategory;
import com.placementprep.repository.InterviewQuestionRepository;
import com.placementprep.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the categorized Interview Question Bank (Java, Python, DBMS, OS, CN, DSA, HR).
 */
@Service
public class QuestionService {

    private final InterviewQuestionRepository questionRepository;
    private final UserRepository userRepository;

    public QuestionService(InterviewQuestionRepository questionRepository,
                           UserRepository userRepository) {
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<QuestionDto> searchQuestions(QuestionCategory category, Difficulty difficulty, String keyword) {
        String cleanKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return questionRepository.searchQuestions(category, difficulty, cleanKeyword).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getCategoryCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (QuestionCategory cat : QuestionCategory.values()) {
            counts.put(cat.name(), questionRepository.countByCategory(cat));
        }
        return counts;
    }

    @Transactional
    public QuestionDto createQuestion(String userEmail, QuestionRequest request) {
        User author = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        InterviewQuestion question = new InterviewQuestion();
        question.setCategory(request.getCategory());
        question.setQuestionText(request.getQuestionText().trim());
        question.setAnswerHint(request.getAnswerHint() != null && !request.getAnswerHint().isBlank()
                ? request.getAnswerHint().trim() : null);
        question.setDifficulty(request.getDifficulty());
        question.setCompanyTag(request.getCompanyTag() != null && !request.getCompanyTag().isBlank()
                ? request.getCompanyTag().trim() : null);
        question.setCreatedBy(author);

        return toDto(questionRepository.save(question));
    }

    @Transactional
    public void deleteQuestion(Long id) {
        InterviewQuestion question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with id: " + id));
        questionRepository.delete(question);
    }

    private QuestionDto toDto(InterviewQuestion q) {
        QuestionDto dto = new QuestionDto();
        dto.setId(q.getId());
        dto.setCategory(q.getCategory().name());
        dto.setQuestionText(q.getQuestionText());
        dto.setAnswerHint(q.getAnswerHint());
        dto.setDifficulty(q.getDifficulty().name());
        dto.setCompanyTag(q.getCompanyTag());
        dto.setCreatedByName(q.getCreatedBy() != null ? q.getCreatedBy().getFullName() : "PlacementPrep Team");
        dto.setCreatedAt(q.getCreatedAt());
        return dto;
    }
}
