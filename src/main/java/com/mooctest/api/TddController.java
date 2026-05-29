package com.mooctest.api;

import com.mooctest.api.dto.*;
import com.mooctest.domain.model.Challenge;
import com.mooctest.domain.model.TddSession;
import com.mooctest.domain.service.TddTrainingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tdd")
public class TddController {

    private final TddTrainingService trainingService;

    public TddController(TddTrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @GetMapping("/challenges")
    public ResponseEntity<List<Map<String, String>>> listChallenges() {
        List<Challenge> challenges = trainingService.listChallenges();
        List<Map<String, String>> result = challenges.stream()
            .map(c -> Map.of("id", c.getId(), "title", c.getTitle(),
                "stories", String.valueOf(c.getStories().size())))
            .toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping("/sessions")
    public ResponseEntity<SessionStatusDto> startSession(@RequestBody StartSessionRequest request) {
        TddSession session = trainingService.startSession(request.getChallengeId());
        TddTrainingService.SessionStatus status = trainingService.getSessionStatus(session.getId());
        return ResponseEntity.ok(new SessionStatusDto(status));
    }

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<SessionStatusDto> getSessionStatus(@PathVariable String sessionId) {
        TddTrainingService.SessionStatus status = trainingService.getSessionStatus(sessionId);
        return ResponseEntity.ok(new SessionStatusDto(status));
    }

    @PostMapping("/sessions/{sessionId}/submit-test")
    public ResponseEntity<SubmissionResponseDto> submitTest(
            @PathVariable String sessionId,
            @RequestBody CodeSubmissionRequest request) {
        TddTrainingService.SubmissionResponse response =
            trainingService.submitTest(sessionId, request.getCode());
        return ResponseEntity.ok(new SubmissionResponseDto(
            response.accepted(), response.newState(), response.feedback()));
    }

    @PostMapping("/sessions/{sessionId}/submit-code")
    public ResponseEntity<SubmissionResponseDto> submitCode(
            @PathVariable String sessionId,
            @RequestBody CodeSubmissionRequest request) {
        TddTrainingService.SubmissionResponse response =
            trainingService.submitCode(sessionId, request.getCode());
        return ResponseEntity.ok(new SubmissionResponseDto(
            response.accepted(), response.newState(), response.feedback()));
    }

    @PostMapping("/sessions/{sessionId}/submit-refactor")
    public ResponseEntity<SubmissionResponseDto> submitRefactor(
            @PathVariable String sessionId,
            @RequestBody CodeSubmissionRequest request) {
        TddTrainingService.SubmissionResponse response =
            trainingService.submitRefactor(sessionId, request.getCode());
        return ResponseEntity.ok(new SubmissionResponseDto(
            response.accepted(), response.newState(), response.feedback()));
    }
}
