package com.placementprep.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ExperienceDto {
    private Long id;
    private Long userId;
    private String authorName;
    private String authorCollege;
    private String authorBranch;
    private Integer authorGraduationYear;

    private Long companyId;
    private String companyName;
    private String companyIndustry;
    private String companyLogoColor;

    private String jobRole;
    private LocalDate interviewDate;
    private Integer numRounds;
    private String difficulty;
    private String technicalQuestions;
    private String codingQuestions;
    private String hrQuestions;
    private String experienceDescription;
    private String preparationTips;
    private String finalResult;

    private boolean bookmarked;
    private int feedbackCount;
    private double averageRating;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorCollege() { return authorCollege; }
    public void setAuthorCollege(String authorCollege) { this.authorCollege = authorCollege; }

    public String getAuthorBranch() { return authorBranch; }
    public void setAuthorBranch(String authorBranch) { this.authorBranch = authorBranch; }

    public Integer getAuthorGraduationYear() { return authorGraduationYear; }
    public void setAuthorGraduationYear(Integer authorGraduationYear) { this.authorGraduationYear = authorGraduationYear; }

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyIndustry() { return companyIndustry; }
    public void setCompanyIndustry(String companyIndustry) { this.companyIndustry = companyIndustry; }

    public String getCompanyLogoColor() { return companyLogoColor; }
    public void setCompanyLogoColor(String companyLogoColor) { this.companyLogoColor = companyLogoColor; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public LocalDate getInterviewDate() { return interviewDate; }
    public void setInterviewDate(LocalDate interviewDate) { this.interviewDate = interviewDate; }

    public Integer getNumRounds() { return numRounds; }
    public void setNumRounds(Integer numRounds) { this.numRounds = numRounds; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getTechnicalQuestions() { return technicalQuestions; }
    public void setTechnicalQuestions(String technicalQuestions) { this.technicalQuestions = technicalQuestions; }

    public String getCodingQuestions() { return codingQuestions; }
    public void setCodingQuestions(String codingQuestions) { this.codingQuestions = codingQuestions; }

    public String getHrQuestions() { return hrQuestions; }
    public void setHrQuestions(String hrQuestions) { this.hrQuestions = hrQuestions; }

    public String getExperienceDescription() { return experienceDescription; }
    public void setExperienceDescription(String experienceDescription) { this.experienceDescription = experienceDescription; }

    public String getPreparationTips() { return preparationTips; }
    public void setPreparationTips(String preparationTips) { this.preparationTips = preparationTips; }

    public String getFinalResult() { return finalResult; }
    public void setFinalResult(String finalResult) { this.finalResult = finalResult; }

    public boolean isBookmarked() { return bookmarked; }
    public void setBookmarked(boolean bookmarked) { this.bookmarked = bookmarked; }

    public int getFeedbackCount() { return feedbackCount; }
    public void setFeedbackCount(int feedbackCount) { this.feedbackCount = feedbackCount; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
