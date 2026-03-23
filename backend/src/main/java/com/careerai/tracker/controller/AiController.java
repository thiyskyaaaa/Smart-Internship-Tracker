package com.careerai.tracker.controller;

import com.careerai.tracker.dto.AiAnalyzeRequest;
import com.careerai.tracker.dto.AiAnalyzeResponse;
import com.careerai.tracker.service.HuggingFaceAiService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final HuggingFaceAiService hugAi;

    public AiController(HuggingFaceAiService hugAi) {
        this.hugAi = hugAi;
    }

    @PostMapping("/analyze")
    @ResponseStatus(HttpStatus.OK)
    public AiAnalyzeResponse analyze(@Valid @RequestBody AiAnalyzeRequest req) {
        return hugAi.analyze(req.getText());
    }
}

