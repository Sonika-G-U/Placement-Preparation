package com.placementprep.service;

import com.placementprep.dto.FeedbackDto;
import com.placementprep.dto.FeedbackRequest;
import com.placementprep.exception.ResourceNotFoundException;
import com.placementprep.model.Feedback;
import com.placementprep.model.InterviewExperience;
import com.placementprep.model.User;
import com.placementprep.repository.FeedbackRepository;
import com.placementprep.repository.InterviewExperienceRepository;
import com.placementprep.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages student reviews/ratings on interview experiences and platform feedback.
 */
@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final InterviewExperienceRepository experienceRepository;

    public FeedbackService(FeedbackRepository feedbackRepository,
                           UserRepository userRepository,
                           InterviewExperienceRepository experienceRepository) {
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
        this.experienceRepository = experienceRepository;
    }

    @Transactional(readOnly = true)
    public List<FeedbackDto> getFeedbackByExperience(Long experienceId) {
        return feedbackRepository.findByExperienceIdWithUser(experienceId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FeedbackDto> getAllFeedback() {
        return feedbackRepository.findAllWithDetails().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public FeedbackDto createFeedback(String userEmail, FeedbackRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Feedback feedback = new Feedback();
        feedback.setUser(user);
        feedback.setRating(request.getRating());
        feedback.setComment(request.getComment().trim());

        if (request.getExperienceId() != null) {
            InterviewExperience exp = experienceRepository.findById(request.getExperienceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Interview experience not found."));
            feedback.setExperience(exp);
            feedback.setCategory("EXPERIENCE_REVIEW");
        } else {
            feedback.setCategory(request.getCategory() != null && !request.getCategory().isBlank()
                    ? request.getCategory().trim() : "PLATFORM_FEEDBACK");
        }

        return toDto(feedbackRepository.save(feedback));
    }

    @Transactional
    public void deleteFeedback(Long id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        feedbackRepository.delete(feedback);
    }

    private FeedbackDto toDto(Feedback f) {
        FeedbackDto dto = new FeedbackDto();
        dto.setId(f.getId());
        dto.setUserId(f.getUser().getId());
        dto.setAuthorName(f.getUser().getFullName());
        if (f.getExperience() != null) {
            dto.setExperienceId(f.getExperience().getId());
            dto.setExperienceSummary(f.getExperience().getCompany().getName() + " - " + f.getExperience().getJobRole());
        }
        dto.setRating(f.getRating());
        dto.setComment(f.getComment());
        dto.setCategory(f.getCategory());
        dto.setCreatedAt(f.getCreatedAt());
        return dto;
    }
}
