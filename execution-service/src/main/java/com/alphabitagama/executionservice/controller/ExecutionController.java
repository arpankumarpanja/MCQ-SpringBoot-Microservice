package com.alphabitagama.executionservice.controller;

import com.alphabitagama.common.constant.HeaderConstants;
import com.alphabitagama.executionservice.client.ExamPaperResponse;
import com.alphabitagama.executionservice.dto.ExecutionDtos.*;
import com.alphabitagama.executionservice.service.ExecutionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/execution")
@RequiredArgsConstructor
public class ExecutionController {

    private final ExecutionService executionService;

    @PostMapping("/start")
    public ResponseEntity<StartResponse> startExam(
            @RequestParam Long examId,
            @RequestHeader(HeaderConstants.USER_ID) Long userId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role,
            @RequestHeader(value = HeaderConstants.EDUCATION_LEVEL, required = false) String educationLevel) {
        if (!"ROLE_STUDENT".equals(role)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(executionService.startAttempt(userId, examId, educationLevel));
    }


    @GetMapping("/exams/{examId}/paper")
    public ResponseEntity<ExamPaperResponse> getExamPaper(
            @PathVariable Long examId,
            @RequestHeader(HeaderConstants.USER_ID) Long userId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role) {
        if (!"ROLE_STUDENT".equals(role)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(executionService.getExamPaper(userId, examId));
    }

    @PostMapping("/sync")
    public ResponseEntity<SyncResponse> syncExam(
            @RequestBody SyncRequest request,
            @RequestHeader(HeaderConstants.USER_ID) Long userId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role) {
        if (!"ROLE_STUDENT".equals(role)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(executionService.syncAttempt(userId, request));
    }
    
    @PostMapping("/submit")
    public ResponseEntity<Void> submitExam(
            @RequestBody SubmitRequest request,
            @RequestHeader(HeaderConstants.USER_ID) Long userId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role) {
        if (!"ROLE_STUDENT".equals(role)) {
            return ResponseEntity.status(403).build();
        }
        executionService.submitAttempt(userId, request);
        return ResponseEntity.ok().build();
    }
}
