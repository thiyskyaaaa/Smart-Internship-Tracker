package com.careerai.tracker.dto;

import jakarta.validation.constraints.NotBlank;

public class AiAnalyzeRequest {
    @NotBlank
    private String text;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}

