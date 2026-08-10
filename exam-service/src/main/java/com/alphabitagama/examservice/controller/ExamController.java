package com.alphabitagama.examservice.controller;

import com.alphabitagama.common.constant.HeaderConstants;
import com.alphabitagama.common.exception.BaseException;
import com.alphabitagama.examservice.dto.ExamDtos.*;
import com.alphabitagama.examservice.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    private void verifyAdmin(String role) {
        if (!"ROLE_ADMIN".equals(role)) {
            throw new BaseException("Access denied. Admin role required.", HttpStatus.FORBIDDEN);
        }
    }

    // --- ADMIN ENDPOINTS ---

    // ------------- EXAMS -----------------
    // create exam -- tested
    @PostMapping("/api/exams")
    public ResponseEntity<ExamResponse> createExam(
            @RequestHeader(HeaderConstants.USER_ROLE) String role,
            @RequestBody ExamRequest request) {
        verifyAdmin(role);
        return new ResponseEntity<>(examService.createExam(request), HttpStatus.CREATED);
    }

    // update exam -- tested
    @PutMapping("/api/exams/{id}")
    public ResponseEntity<ExamResponse> updateExam(
            @PathVariable Long id,
            @RequestHeader(HeaderConstants.USER_ROLE) String role,
            @RequestBody ExamRequest request) {
        verifyAdmin(role);
        return ResponseEntity.ok(examService.updateExam(id, request));
    }

    // delete exam -- not tested
    @DeleteMapping("/api/exams/{id}")
    public ResponseEntity<Void> deleteExam(
            @PathVariable Long id,
            @RequestHeader(HeaderConstants.USER_ROLE) String role) {
        verifyAdmin(role);
        examService.deleteExam(id);
        return ResponseEntity.noContent().build();
    }

    // get all exams for admin -- tested
    @GetMapping("/api/exams/all")
    public ResponseEntity<List<ExamResponse>> getAllExamsForAdmin(
            @RequestHeader(HeaderConstants.USER_ROLE) String role) {
        verifyAdmin(role);
        return ResponseEntity.ok(examService.getAllExamsForAdmin());
    }

    // ------------- QUESTIONS with OPTIONS -----------------
    // create question with options -- tested
    @PostMapping("/api/exams/{examId}/questions")
    public ResponseEntity<Void> addQuestion(
            @PathVariable Long examId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role,
            @RequestBody QuestionRequest request) {
        verifyAdmin(role);
        examService.addQuestion(examId, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    //update question with options -- tested
    @PutMapping("/api/questions/{questionId}")
    public ResponseEntity<Void> updateQuestion(
            @PathVariable Long questionId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role,
            @RequestBody QuestionRequest request) {
        verifyAdmin(role);
        examService.updateQuestion(questionId, request);
        return ResponseEntity.ok().build();
    }

    // delete question with options -- not tested
    @DeleteMapping("/api/questions/{questionId}")
    public ResponseEntity<Void> deleteQuestion(
            @PathVariable Long questionId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role) {
        verifyAdmin(role);
        examService.deleteQuestion(questionId);
        return ResponseEntity.noContent().build();
    }

    // get all questions for an exam -- tested
    @GetMapping("/api/exams/{examId}/questions")
    public ResponseEntity<List<QuestionAdminResponse>> getQuestionsForExam(
            @PathVariable Long examId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role) {
        verifyAdmin(role);
        return ResponseEntity.ok(examService.getQuestionsForExam(examId));
    }

    // get all options for a question -- tested
    @GetMapping("/api/questions/{questionId}/options")
    public ResponseEntity<List<OptionAdminResponse>> getOptionsForQuestion(
            @PathVariable Long questionId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role) {
        verifyAdmin(role);
        return ResponseEntity.ok(examService.getOptionsForQuestion(questionId));
    }


    // ------------- OPTIONS -----------------
    // managing options is done via question endpoints, but these are provided for direct access if needed
    @PostMapping("/api/questions/{questionId}/options")
    public ResponseEntity<Void> addOption(
            @PathVariable Long questionId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role,
            @RequestBody OptionRequest request) {
        verifyAdmin(role);
        examService.addOptionToQuestion(questionId, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/api/options/{optionId}")
    public ResponseEntity<Void> updateOption(
            @PathVariable Long optionId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role,
            @RequestBody OptionRequest request) {
        verifyAdmin(role);
        examService.updateOption(optionId, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/api/options/{optionId}")
    public ResponseEntity<Void> deleteOption(
            @PathVariable Long optionId,
            @RequestHeader(HeaderConstants.USER_ROLE) String role) {
        verifyAdmin(role);
        examService.deleteOption(optionId);
        return ResponseEntity.noContent().build();
    }

    // ------------- EXAM PAPER PREVIEW-----------------
    // get exam paper for admin as preview -- tested
    @GetMapping("/api/exams/{id}/paper")
    public ResponseEntity<ExamPaperResponse> getExamPaper(
            @PathVariable Long id,
            @RequestHeader(HeaderConstants.USER_ROLE) String role) {
        if (!"ROLE_ADMIN".equals(role)) {
            throw new BaseException("Access denied only for admins.", HttpStatus.FORBIDDEN);
        }
        // Returns paper with correctOptions safely stripped out by DTO
        return ResponseEntity.ok(examService.getExamPaper(id));
    }

    // --- STUDENT ENDPOINTS ---

    // get allocated exams for student according to their education level and course section -- tested
    @GetMapping("/api/exams/my-allocated-exams")
    public ResponseEntity<List<ExamResponse>> getMyAllocatedExams(
            @RequestHeader(HeaderConstants.USER_ROLE) String role,
            @RequestHeader(HeaderConstants.EDUCATION_LEVEL) String educationLevel,
            @RequestHeader(HeaderConstants.COURSE_SECTION) String courseSection) {
        if (!"ROLE_STUDENT".equals(role)) {
            throw new BaseException("Access denied. Student role required.", HttpStatus.FORBIDDEN);
        }
        return ResponseEntity.ok(examService.getAllocatedExams(educationLevel, courseSection));
    }

}
