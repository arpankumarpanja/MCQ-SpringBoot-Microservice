package com.alphabitagama.executionservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "exam-service", path = "/internal/exams")
public interface ExamServiceClient {

    @GetMapping("/{examId}/metadata")
    ExamMetadataDto getExamMetadata(@PathVariable("examId") Long examId);

    @GetMapping("/{examId}/answer-key")
    AnswerKeyResponse getAnswerKey(@PathVariable("examId") Long examId);

    @GetMapping("/{examId}/paper")
    ExamPaperResponse getExamPaper(@PathVariable("examId") Long examId);
}
