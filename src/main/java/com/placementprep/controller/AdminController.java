package com.placementprep.controller;

import com.placementprep.dto.*;
import com.placementprep.model.enums.Role;
import com.placementprep.repository.*;
import com.placementprep.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Protected Admin endpoints for managing students, experiences, companies, questions, and feedback.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final InterviewExperienceRepository experienceRepository;
    private final InterviewQuestionRepository questionRepository;
    private final FeedbackRepository feedbackRepository;
    private final AuthService authService;
    private final CompanyService companyService;
    private final ExperienceService experienceService;
    private final QuestionService questionService;
    private final FeedbackService feedbackService;

    public AdminController(UserRepository userRepository,
                           CompanyRepository companyRepository,
                           InterviewExperienceRepository experienceRepository,
                           InterviewQuestionRepository questionRepository,
                           FeedbackRepository feedbackRepository,
                           AuthService authService,
                           CompanyService companyService,
                           ExperienceService experienceService,
                           QuestionService questionService,
                           FeedbackService feedbackService) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.experienceRepository = experienceRepository;
        this.questionRepository = questionRepository;
        this.feedbackRepository = feedbackRepository;
        this.authService = authService;
        this.companyService = companyService;
        this.experienceService = experienceService;
        this.questionService = questionService;
        this.feedbackService = feedbackService;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getAdminStats() {
        return ResponseEntity.ok(Map.of(
                "totalStudents", userRepository.countByRole(Role.STUDENT),
                "totalUsers", userRepository.count(),
                "totalExperiences", experienceRepository.count(),
                "totalCompanies", companyRepository.count(),
                "totalQuestions", questionRepository.count(),
                "totalFeedback", feedbackRepository.count()
        ));
    }

    @GetMapping("/students")
    @Transactional(readOnly = true)
    public ResponseEntity<List<UserProfileDto>> getAllStudents() {
        List<UserProfileDto> users = userRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(authService::toProfileDto)
                .toList();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/experiences")
    public ResponseEntity<List<ExperienceDto>> getAllExperiences() {
        return ResponseEntity.ok(experienceService.searchExperiences(null, null, null, null, null, null));
    }

    @DeleteMapping("/experiences/{id}")
    public ResponseEntity<Map<String, String>> deleteExperience(@PathVariable Long id) {
        experienceService.adminDeleteExperience(id);
        return ResponseEntity.ok(Map.of("message", "Experience removed by administrator"));
    }

    @PostMapping("/companies")
    public ResponseEntity<CompanyDto> createCompany(@Valid @RequestBody CompanyRequest request) {
        return new ResponseEntity<>(companyService.createCompany(request), HttpStatus.CREATED);
    }

    @PutMapping("/companies/{id}")
    public ResponseEntity<CompanyDto> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.ok(companyService.updateCompany(id, request));
    }

    @DeleteMapping("/companies/{id}")
    public ResponseEntity<Map<String, String>> deleteCompany(@PathVariable Long id) {
        companyService.deleteCompany(id);
        return ResponseEntity.ok(Map.of("message", "Company deleted successfully"));
    }

    @DeleteMapping("/questions/{id}")
    public ResponseEntity<Map<String, String>> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.ok(Map.of("message", "Question deleted successfully"));
    }

    @GetMapping("/feedback")
    public ResponseEntity<List<FeedbackDto>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    @DeleteMapping("/feedback/{id}")
    public ResponseEntity<Map<String, String>> deleteFeedback(@PathVariable Long id) {
        feedbackService.deleteFeedback(id);
        return ResponseEntity.ok(Map.of("message", "Feedback deleted successfully"));
    }
}
