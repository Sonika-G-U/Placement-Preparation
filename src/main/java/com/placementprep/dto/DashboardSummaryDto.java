package com.placementprep.dto;

import java.util.List;

public class DashboardSummaryDto {
    private long totalExperiences;
    private long totalCompanies;
    private long totalQuestions;
    private long totalStudents;
    private long myBookmarksCount;
    private long mySharedCount;
    private List<ExperienceDto> recentExperiences;
    private List<CompanyDto> availableCompanies;
    private List<ExperienceDto> bookmarkedExperiences;

    public long getTotalExperiences() { return totalExperiences; }
    public void setTotalExperiences(long totalExperiences) { this.totalExperiences = totalExperiences; }

    public long getTotalCompanies() { return totalCompanies; }
    public void setTotalCompanies(long totalCompanies) { this.totalCompanies = totalCompanies; }

    public long getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(long totalQuestions) { this.totalQuestions = totalQuestions; }

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getMyBookmarksCount() { return myBookmarksCount; }
    public void setMyBookmarksCount(long myBookmarksCount) { this.myBookmarksCount = myBookmarksCount; }

    public long getMySharedCount() { return mySharedCount; }
    public void setMySharedCount(long mySharedCount) { this.mySharedCount = mySharedCount; }

    public List<ExperienceDto> getRecentExperiences() { return recentExperiences; }
    public void setRecentExperiences(List<ExperienceDto> recentExperiences) { this.recentExperiences = recentExperiences; }

    public List<CompanyDto> getAvailableCompanies() { return availableCompanies; }
    public void setAvailableCompanies(List<CompanyDto> availableCompanies) { this.availableCompanies = availableCompanies; }

    public List<ExperienceDto> getBookmarkedExperiences() { return bookmarkedExperiences; }
    public void setBookmarkedExperiences(List<ExperienceDto> bookmarkedExperiences) { this.bookmarkedExperiences = bookmarkedExperiences; }
}
