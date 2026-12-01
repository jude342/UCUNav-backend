package com.ucunav.backend.controller;

import com.ucunav.backend.dto.AskUCUNavRequest;
import com.ucunav.backend.entity.User;
import com.ucunav.backend.service.AskUCUNavService;
import com.ucunav.backend.util.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AskUCUNavController {

    private final AskUCUNavService askService;

    public AskUCUNavController(AskUCUNavService askService) {
        this.askService = askService;
    }

    @PostMapping("/api/ask-ucunav")
    public ResponseEntity<Map<String, String>> ask(@Valid @RequestBody AskUCUNavRequest request) {
        User user = CurrentUserProvider.getCurrentUser();
        String answer = askService.ask(request.getQuestion(), user.getId());
        return ResponseEntity.ok(Map.of("answer", answer));
    }
}
