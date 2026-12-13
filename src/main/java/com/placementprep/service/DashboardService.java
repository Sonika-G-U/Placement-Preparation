package com.placementprep.service;

import com.placementprep.dto.CompanyDto;
import com.placementprep.dto.DashboardSummaryDto;
import com.placementprep.dto.ExperienceDto;
import com.placementprep.model.User;
import com.placementprep.model.enums.Role;
import com.placementprep.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Aggregates live statistics, recent experiences, companies, and bookmarks for the Student Dashboard.
 */
@Service
public class DashboardService {

    private final InterviewExperienceRepository experienceRepository;
    private final CompanyRepository companyRepository;
    private final InterviewQuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final BookmarkRepository bookmarkRepository;
    private final ExperienceService experienceService;
    private final CompanyService companyService;

    public DashboardService(InterviewExperienceRepository experienceRepository,
                            CompanyRepository companyRepository,
                            InterviewQuestionRepository questionRepository,
                            UserRepository userRepository,
                            BookmarkRepository bookmarkRepository,
                            ExperienceService experienceService,
                            CompanyService companyService) {
        this.experienceRepository = experienceRepository;
        this.companyRepository = companyRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.experienceService = experienceService;
        this.companyService = companyService;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryDto getSummary(String currentUserEmail) {
        DashboardSummaryDto summary = new DashboardSummaryDto();
        summary.setTotalExperiences(experienceRepository.count());
        summary.setTotalCompanies(companyRepository.count());
        summary.setTotalQuestions(questionRepository.count());
        summary.setTotalStudents(userRepository.countByRole(Role.STUDENT));

        Set<Long> bookmarkedIds = experienceService.getBookmarkedIdsForEmail(currentUserEmail);

        List<ExperienceDto> recent = experienceRepository.findAllWithDetails().stream()
                .limit(6)
                .map(exp -> experienceService.toDto(exp, bookmarkedIds.contains(exp.getId())))
                .toList();
        summary.setRecentExperiences(recent);

        List<CompanyDto> companies = companyService.getCompanies(null);
        summary.setAvailableCompanies(companies);

        if (currentUserEmail != null && !currentUserEmail.isBlank()) {
            User user = userRepository.findByEmail(currentUserEmail).orElse(null);
            if (user != null) {
                summary.setMyBookmarksCount(bookmarkRepository.countByUserId(user.getId()));
                summary.setMySharedCount(experienceRepository.findByUserIdWithDetails(user.getId()).size());
                List<ExperienceDto> saved = bookmarkRepository.findByUserIdWithExperience(user.getId()).stream()
                        .limit(4)
                        .map(b -> experienceService.toDto(b.getExperience(), true))
                        .toList();
                summary.setBookmarkedExperiences(saved);
            } else {
                summary.setBookmarkedExperiences(List.of());
            }
        } else {
            summary.setMyBookmarksCount(0);
            summary.setMySharedCount(0);
            summary.setBookmarkedExperiences(List.of());
        }

        return summary;
    }
}
