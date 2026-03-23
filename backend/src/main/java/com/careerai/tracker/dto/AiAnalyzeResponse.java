package com.careerai.tracker.dto;

import java.util.List;

public class AiAnalyzeResponse {
    private List<String> keySkills;
    private String feedback;

    public List<String> getKeySkills() {
        return keySkills;
    }

    public void setKeySkills(List<String> keySkills) {
        this.keySkills = keySkills;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}

