package com.ucunav.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AskUCUNavRequest {

    @NotBlank(message = "Question is required.")
    @Size(max = 400, message = "Question must be 400 characters or fewer.")
    private String question;

    public AskUCUNavRequest() {
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}
