package com.alphabitagama.examservice.controller;

import com.alphabitagama.examservice.dto.ExamDtos.AnswerKeyResponse;
import com.alphabitagama.examservice.dto.ExamDtos.ExamPaperResponse;
import com.alphabitagama.examservice.dto.ExamDtos.ExamMetadataDto;
import com.alphabitagama.examservice.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Isolated endpoints for internal service-to-service communication via Feign.
 * Not routed through API Gateway mapping to prevent public access.
 */
@RestController
@RequestMapping("/internal/exams")
@RequiredArgsConstructor
public class InternalExamController {

    private final ExamService examService;

    @GetMapping("/{id}/metadata")
    public ResponseEntity<ExamMetadataDto> getExamMetadata(@PathVariable Long id) {
        return ResponseEntity.ok(examService.getExamMetadata(id));
    }

    @GetMapping("/{id}/answer-key")
    public ResponseEntity<AnswerKeyResponse> getAnswerKey(@PathVariable Long id) {
        return ResponseEntity.ok(examService.getAnswerKey(id));
    }

    @GetMapping("/{id}/paper")
    public ResponseEntity<ExamPaperResponse> getExamPaper(@PathVariable Long id) {
        return ResponseEntity.ok(examService.getExamPaper(id));
    }
}
