package com.placementprep.service;

import com.placementprep.dto.ExperienceDto;
import com.placementprep.dto.ExperienceRequest;
import com.placementprep.exception.BadRequestException;
import com.placementprep.exception.ResourceNotFoundException;
import com.placementprep.model.Company;
import com.placementprep.model.Feedback;
import com.placementprep.model.InterviewExperience;
import com.placementprep.model.User;
import com.placementprep.model.enums.Difficulty;
import com.placementprep.model.enums.FinalResult;
import com.placementprep.model.enums.Role;
import com.placementprep.repository.BookmarkRepository;
import com.placementprep.repository.CompanyRepository;
import com.placementprep.repository.FeedbackRepository;
import com.placementprep.repository.InterviewExperienceRepository;
import com.placementprep.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Handles creation, filtering, retrieval, and deletion of student interview experiences.
 */
@Service
public class ExperienceService {

    private final InterviewExperienceRepository experienceRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final BookmarkRepository bookmarkRepository;
    private final FeedbackRepository feedbackRepository;
    private final CompanyService companyService;

    public ExperienceService(InterviewExperienceRepository experienceRepository,
                             CompanyRepository companyRepository,
                             UserRepository userRepository,
                             BookmarkRepository bookmarkRepository,
                             FeedbackRepository feedbackRepository,
                             CompanyService companyService) {
        this.experienceRepository = experienceRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.feedbackRepository = feedbackRepository;
        this.companyService = companyService;
    }

    @Transactional(readOnly = true)
    public List<ExperienceDto> searchExperiences(
            Long companyId,
            String companyName,
            String jobRole,
            Difficulty difficulty,
            FinalResult finalResult,
            String currentUserEmail) {

        String cleanCompany = (companyName == null || companyName.isBlank()) ? null : companyName.trim();
        String cleanRole = (jobRole == null || jobRole.isBlank()) ? null : jobRole.trim();

        List<InterviewExperience> list = experienceRepository.searchExperiences(
                companyId, cleanCompany, cleanRole, difficulty, finalResult);

        Set<Long> bookmarkedIds = getBookmarkedIdsForEmail(currentUserEmail);
        return list.stream()
                .map(exp -> toDto(exp, bookmarkedIds.contains(exp.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ExperienceDto getExperienceById(Long id, String currentUserEmail) {
        InterviewExperience exp = experienceRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview experience not found with id: " + id));
        Set<Long> bookmarkedIds = getBookmarkedIdsForEmail(currentUserEmail);
        return toDto(exp, bookmarkedIds.contains(exp.getId()));
    }

    @Transactional(readOnly = true)
    public List<ExperienceDto> getExperiencesByUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Set<Long> bookmarkedIds = new HashSet<>(bookmarkRepository.findBookmarkedExperienceIdsByUserId(user.getId()));
        return experienceRepository.findByUserIdWithDetails(user.getId()).stream()
                .map(exp -> toDto(exp, bookmarkedIds.contains(exp.getId())))
                .toList();
    }

    @Transactional
    public ExperienceDto createExperience(String userEmail, ExperienceRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Company company;
        if (request.getCompanyId() != null) {
            company = companyRepository.findById(request.getCompanyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Selected company not found."));
        } else if (request.getCompanyName() != null && !request.getCompanyName().isBlank()) {
            company = companyService.findOrCreateByName(request.getCompanyName());
        } else {
            throw new BadRequestException("Please select a company or enter a company name.");
        }

        InterviewExperience exp = new InterviewExperience();
        exp.setUser(user);
        exp.setCompany(company);
        exp.setJobRole(request.getJobRole().trim());
        exp.setInterviewDate(request.getInterviewDate());
        exp.setNumRounds(request.getNumRounds());
        exp.setDifficulty(request.getDifficulty());
        exp.setTechnicalQuestions(trimOrNull(request.getTechnicalQuestions()));
        exp.setCodingQuestions(trimOrNull(request.getCodingQuestions()));
        exp.setHrQuestions(trimOrNull(request.getHrQuestions()));
        exp.setExperienceDescription(request.getExperienceDescription().trim());
        exp.setPreparationTips(trimOrNull(request.getPreparationTips()));
        exp.setFinalResult(request.getFinalResult());

        InterviewExperience saved = experienceRepository.save(exp);
        return toDto(saved, false);
    }

    @Transactional
    public void deleteExperience(Long id, String requesterEmail) {
        InterviewExperience exp = experienceRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview experience not found with id: " + id));

        User requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        boolean isAdmin = requester.getRole() == Role.ADMIN;
        boolean isOwner = exp.getUser().getId().equals(requester.getId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You can only delete your own interview experiences.");
        }

        experienceRepository.delete(exp);
    }

    @Transactional
    public void adminDeleteExperience(Long id) {
        InterviewExperience exp = experienceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview experience not found with id: " + id));
        experienceRepository.delete(exp);
    }

    public Set<Long> getBookmarkedIdsForEmail(String email) {
        if (email == null || email.isBlank()) {
            return Set.of();
        }
        return userRepository.findByEmail(email)
                .map(user -> new HashSet<>(bookmarkRepository.findBookmarkedExperienceIdsByUserId(user.getId())))
                .orElse(new HashSet<>());
    }

    public ExperienceDto toDto(InterviewExperience exp, boolean bookmarked) {
        List<Feedback> feedbackList = feedbackRepository.findByExperienceIdWithUser(exp.getId());
        double avgRating = feedbackList.isEmpty()
                ? 0.0
                : feedbackList.stream().mapToInt(Feedback::getRating).average().orElse(0.0);

        ExperienceDto dto = new ExperienceDto();
        dto.setId(exp.getId());
        dto.setUserId(exp.getUser().getId());
        dto.setAuthorName(exp.getUser().getFullName());
        dto.setAuthorCollege(exp.getUser().getCollege());
        dto.setAuthorBranch(exp.getUser().getBranch());
        dto.setAuthorGraduationYear(exp.getUser().getGraduationYear());

        dto.setCompanyId(exp.getCompany().getId());
        dto.setCompanyName(exp.getCompany().getName());
        dto.setCompanyIndustry(exp.getCompany().getIndustry());
        dto.setCompanyLogoColor(exp.getCompany().getLogoColor());

        dto.setJobRole(exp.getJobRole());
        dto.setInterviewDate(exp.getInterviewDate());
        dto.setNumRounds(exp.getNumRounds());
        dto.setDifficulty(exp.getDifficulty().name());
        dto.setTechnicalQuestions(exp.getTechnicalQuestions());
        dto.setCodingQuestions(exp.getCodingQuestions());
        dto.setHrQuestions(exp.getHrQuestions());
        dto.setExperienceDescription(exp.getExperienceDescription());
        dto.setPreparationTips(exp.getPreparationTips());
        dto.setFinalResult(exp.getFinalResult().name());

        dto.setBookmarked(bookmarked);
        dto.setFeedbackCount(feedbackList.size());
        dto.setAverageRating(Math.round(avgRating * 10.0) / 10.0);
        dto.setCreatedAt(exp.getCreatedAt());
        return dto;
    }

    private String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
