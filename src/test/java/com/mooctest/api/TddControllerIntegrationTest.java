package com.mooctest.api;

import com.mooctest.api.dto.CodeSubmissionRequest;
import com.mooctest.api.dto.StartSessionRequest;
import com.mooctest.api.dto.SessionStatusDto;
import com.mooctest.api.dto.SubmissionResponseDto;
import com.mooctest.domain.model.TddState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TddControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() {
        return "http://localhost:" + port + "/api/tdd";
    }

    @Test
    @DisplayName("Should list available challenges")
    void shouldListChallenges() {
        ResponseEntity<java.util.List> response = restTemplate.getForEntity(
            baseUrl() + "/challenges", java.util.List.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isEmpty());
    }

    @Test
    @DisplayName("Should start a session and return RED state")
    void shouldStartSession() {
        StartSessionRequest request = new StartSessionRequest();
        request.setChallengeId("fizzbuzz");

        ResponseEntity<SessionStatusDto> response = restTemplate.postForEntity(
            baseUrl() + "/sessions", request, SessionStatusDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        SessionStatusDto status = response.getBody();
        assertNotNull(status);
        assertEquals(TddState.RED, status.getCurrentState());
        assertNotNull(status.getSessionId());
        assertEquals(0, status.getStoryIndex());
        assertEquals(2, status.getTotalStories());
    }

    @Test
    @DisplayName("Should reject submitCode in RED state via API")
    void shouldRejectSubmitCodeInRedState() {
        // Start session
        StartSessionRequest startReq = new StartSessionRequest();
        startReq.setChallengeId("fizzbuzz");
        ResponseEntity<SessionStatusDto> startResp = restTemplate.postForEntity(
            baseUrl() + "/sessions", startReq, SessionStatusDto.class);
        String sessionId = startResp.getBody().getSessionId();

        // Try submitting code in RED state (should be rejected)
        CodeSubmissionRequest codeReq = new CodeSubmissionRequest();
        codeReq.setCode("public class FizzBuzz { }");

        ResponseEntity<SubmissionResponseDto> response = restTemplate.postForEntity(
            baseUrl() + "/sessions/" + sessionId + "/submit-code",
            codeReq, SubmissionResponseDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertFalse(response.getBody().isAccepted());
        assertEquals(TddState.RED, response.getBody().getNewState());
    }

    @Test
    @DisplayName("Should get session status")
    void shouldGetSessionStatus() {
        StartSessionRequest startReq = new StartSessionRequest();
        startReq.setChallengeId("fizzbuzz");
        ResponseEntity<SessionStatusDto> startResp = restTemplate.postForEntity(
            baseUrl() + "/sessions", startReq, SessionStatusDto.class);
        String sessionId = startResp.getBody().getSessionId();

        ResponseEntity<SessionStatusDto> response = restTemplate.getForEntity(
            baseUrl() + "/sessions/" + sessionId, SessionStatusDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(sessionId, response.getBody().getSessionId());
        assertEquals(TddState.RED, response.getBody().getCurrentState());
    }
}
