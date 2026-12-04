package com.example.food2luck.gpt.controller;

import com.example.food2luck.common.web.CurrentUser;
import com.example.food2luck.gpt.dto.GptRequest;
import com.example.food2luck.gpt.dto.GptResponse;
import com.example.food2luck.gpt.service.GptService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/gpt")
public class GptController {

    private final GptService gptService;

    public GptController(GptService gptService) {
        this.gptService = gptService;
    }

    @PostMapping("/ask")
    public GptResponse ask(@RequestBody GptRequest request, Authentication authentication) {
        return gptService.ask(CurrentUser.idOrNull(authentication), request);
    }
}
