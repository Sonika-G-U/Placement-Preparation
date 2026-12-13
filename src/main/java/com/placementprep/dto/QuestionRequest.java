package com.placementprep.dto;

import com.placementprep.model.enums.Difficulty;
import com.placementprep.model.enums.QuestionCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class QuestionRequest {

    @NotNull(message = "Category is required")
    private QuestionCategory category;

    @NotBlank(message = "Question text is required")
    @Size(min = 5, message = "Question text must be at least 5 characters")
    private String questionText;

    private String answerHint;

    @NotNull(message = "Difficulty is required")
    private Difficulty difficulty;

    @Size(max = 80)
    private String companyTag;

    public QuestionCategory getCategory() { return category; }
    public void setCategory(QuestionCategory category) { this.category = category; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getAnswerHint() { return answerHint; }
    public void setAnswerHint(String answerHint) { this.answerHint = answerHint; }

    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }

    public String getCompanyTag() { return companyTag; }
    public void setCompanyTag(String companyTag) { this.companyTag = companyTag; }
}
