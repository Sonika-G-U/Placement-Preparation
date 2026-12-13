package com.placementprep.controller;

import com.placementprep.dto.QuestionDto;
import com.placementprep.dto.QuestionRequest;
import com.placementprep.model.enums.Difficulty;
import com.placementprep.model.enums.QuestionCategory;
import com.placementprep.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST endpoints for the categorized Interview Question Bank.
 */
@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public ResponseEntity<List<QuestionDto>> getQuestions(
            @RequestParam(required = false) QuestionCategory category,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(questionService.searchQuestions(category, difficulty, keyword));
    }

    @GetMapping("/counts")
    public ResponseEntity<Map<String, Long>> getCategoryCounts() {
        return ResponseEntity.ok(questionService.getCategoryCounts());
    }

    @PostMapping
    public ResponseEntity<QuestionDto> createQuestion(
            Authentication authentication,
            @Valid @RequestBody QuestionRequest request) {
        return new ResponseEntity<>(
                questionService.createQuestion(authentication.getName(), request),
                HttpStatus.CREATED
        );
    }
}
