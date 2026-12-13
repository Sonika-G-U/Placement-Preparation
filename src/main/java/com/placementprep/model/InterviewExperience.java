package com.placementprep.model;

import com.placementprep.model.enums.Difficulty;
import com.placementprep.model.enums.FinalResult;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a student's shared campus interview experience.
 * Linked to both a User (author) and a Company via foreign keys.
 */
@Entity
@Table(name = "interview_experiences")
public class InterviewExperience {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "job_role", nullable = false, length = 100)
    private String jobRole;

    @Column(name = "interview_date", nullable = false)
    private LocalDate interviewDate;

    @Column(name = "num_rounds", nullable = false)
    private Integer numRounds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty;

    @Column(name = "technical_questions", columnDefinition = "TEXT")
    private String technicalQuestions;

    @Column(name = "coding_questions", columnDefinition = "TEXT")
    private String codingQuestions;

    @Column(name = "hr_questions", columnDefinition = "TEXT")
    private String hrQuestions;

    @Column(name = "experience_description", columnDefinition = "TEXT", nullable = false)
    private String experienceDescription;

    @Column(name = "preparation_tips", columnDefinition = "TEXT")
    private String preparationTips;

    @Enumerated(EnumType.STRING)
    @Column(name = "final_result", nullable = false, length = 20)
    private FinalResult finalResult;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "experience", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Bookmark> bookmarks = new ArrayList<>();

    @OneToMany(mappedBy = "experience", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Feedback> feedbackList = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public InterviewExperience() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public LocalDate getInterviewDate() { return interviewDate; }
    public void setInterviewDate(LocalDate interviewDate) { this.interviewDate = interviewDate; }

    public Integer getNumRounds() { return numRounds; }
    public void setNumRounds(Integer numRounds) { this.numRounds = numRounds; }

    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }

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

    public FinalResult getFinalResult() { return finalResult; }
    public void setFinalResult(FinalResult finalResult) { this.finalResult = finalResult; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<Bookmark> getBookmarks() { return bookmarks; }
    public void setBookmarks(List<Bookmark> bookmarks) { this.bookmarks = bookmarks; }

    public List<Feedback> getFeedbackList() { return feedbackList; }
    public void setFeedbackList(List<Feedback> feedbackList) { this.feedbackList = feedbackList; }
}
