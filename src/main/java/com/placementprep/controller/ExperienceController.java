package com.placementprep.controller;

import com.placementprep.dto.ExperienceDto;
import com.placementprep.dto.ExperienceRequest;
import com.placementprep.model.enums.Difficulty;
import com.placementprep.model.enums.FinalResult;
import com.placementprep.service.ExperienceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST endpoints for sharing, searching, filtering, and reading interview experiences.
 */
@RestController
@RequestMapping("/api/experiences")
public class ExperienceController {

    private final ExperienceService experienceService;

    public ExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    @GetMapping
    public ResponseEntity<List<ExperienceDto>> getExperiences(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String jobRole,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) FinalResult finalResult,
            Authentication authentication) {
        return ResponseEntity.ok(experienceService.searchExperiences(
                companyId, companyName, jobRole, difficulty, finalResult, extractEmail(authentication)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExperienceDto> getExperienceById(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(experienceService.getExperienceById(id, extractEmail(authentication)));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ExperienceDto>> getMyExperiences(Authentication authentication) {
        return ResponseEntity.ok(experienceService.getExperiencesByUser(authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<ExperienceDto> createExperience(
            Authentication authentication,
            @Valid @RequestBody ExperienceRequest request) {
        ExperienceDto created = experienceService.createExperience(authentication.getName(), request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteExperience(
            @PathVariable Long id,
            Authentication authentication) {
        experienceService.deleteExperience(id, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Interview experience deleted successfully"));
    }

    private String extractEmail(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return authentication.getName();
        }
        return null;
    }
}
