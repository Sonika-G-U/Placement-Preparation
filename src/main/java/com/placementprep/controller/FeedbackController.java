package com.placementprep.controller;

import com.placementprep.dto.FeedbackDto;
import com.placementprep.dto.FeedbackRequest;
import com.placementprep.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for posting and reading feedback/ratings on interview experiences.
 */
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping("/experience/{experienceId}")
    public ResponseEntity<List<FeedbackDto>> getFeedbackForExperience(@PathVariable Long experienceId) {
        return ResponseEntity.ok(feedbackService.getFeedbackByExperience(experienceId));
    }

    @PostMapping
    public ResponseEntity<FeedbackDto> submitFeedback(
            Authentication authentication,
            @Valid @RequestBody FeedbackRequest request) {
        return new ResponseEntity<>(
                feedbackService.createFeedback(authentication.getName(), request),
                HttpStatus.CREATED
        );
    }
}
