package com.SportsSpherePortal.Controller;


import com.SportsSpherePortal.Service.AiService;
import com.SportsSpherePortal.Util.LLMRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/llm")
@RequiredArgsConstructor
public class AiController {

    private final AiService llmService;

    @PostMapping("/ask")
    public String askQuestion(@RequestBody LLMRequest llmRequest) {
        return llmService.askLLM(llmRequest.getQuestion());
    }

}


