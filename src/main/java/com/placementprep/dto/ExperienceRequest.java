package com.placementprep.dto;

import com.placementprep.model.enums.Difficulty;
import com.placementprep.model.enums.FinalResult;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class ExperienceRequest {

    private Long companyId;

    @Size(max = 100, message = "Company name must be at most 100 characters")
    private String companyName;

    @NotBlank(message = "Job role is required")
    @Size(max = 100, message = "Job role must be at most 100 characters")
    private String jobRole;

    @NotNull(message = "Interview date is required")
    private LocalDate interviewDate;

    @NotNull(message = "Number of interview rounds is required")
    @Min(value = 1, message = "Rounds must be at least 1")
    @Max(value = 15, message = "Rounds must be at most 15")
    private Integer numRounds;

    @NotNull(message = "Difficulty level is required")
    private Difficulty difficulty;

    private String technicalQuestions;
    private String codingQuestions;
    private String hrQuestions;

    @NotBlank(message = "Interview experience description is required")
    @Size(min = 20, message = "Please write at least 20 characters describing your experience")
    private String experienceDescription;

    private String preparationTips;

    @NotNull(message = "Final result is required")
    private FinalResult finalResult;

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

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
}
