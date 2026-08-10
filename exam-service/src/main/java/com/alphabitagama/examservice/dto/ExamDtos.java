package com.alphabitagama.examservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class ExamDtos {

    @Data
    public static class ExamRequest {
        private String examName;
        private Integer totalMarks;
        private Integer maxAttempt;
        private String educationLevel;
        private String courseSection;
        private Integer duration;
        private String examStatus;
        private String answerStatus;
        private String examType;
    }

    @Data
    public static class ExamResponse {
        private Long id;
        private String examName;
        private Integer totalMarks;
        private Integer maxAttempt;
        private String educationLevel;
        private String courseSection;
        private Integer duration;
        private String examStatus;
        private String answerStatus;
        private String examType;
        private LocalDateTime createdAt;
    }

    @Data
    public static class QuestionRequest {
        private String questionText;
        private String questionImageUrl;
        private Integer marks;
        private Integer negativeMarks;
        private Integer correctOption; // ordinal
        private List<OptionRequest> options; // Admin adds all options at once dynamically
    }

    @Data
    public static class OptionRequest {
        private Integer optionId; // ordinal
        private String optionText;
        private String optionImageUrl;
    }

    // --- ADMIN VIEW DTOS (Includes correct answers) ---

    @Data
    public static class QuestionAdminResponse {
        private Long id;
        private String questionText;
        private String questionImageUrl;
        private Integer marks;
        private Integer negativeMarks;
        private Integer correctOption;
        private List<OptionAdminResponse> options;
    }

    @Data
    public static class OptionAdminResponse {
        private Long id;
        private Integer optionId;
        private String optionText;
        private String optionImageUrl;
    }

    // --- STUDENT PAPER DTOS (Stripped of answers) ---

    @Data
    public static class ExamPaperResponse {
        private Long id;
        private String examName;
        private Integer totalMarks;
        private Integer duration;
        private List<QuestionPaperResponse> questions;
    }

    @Data
    public static class QuestionPaperResponse {
        private Long id;
        private String questionText;
        private String questionImageUrl;
        private Integer marks;
        private Integer negativeMarks;
        private List<OptionPaperResponse> options;
        // correctOption purposefully excluded!
    }

    @Data
    public static class OptionPaperResponse {
        private Long id;
        private Integer optionId;
        private String optionText;
        private String optionImageUrl;
    }

    // --- INTERNAL SERVICE DTOS (Metadata & Answer Keys) ---

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExamMetadataDto {
        private Long id;
        private Integer duration;
        private Integer maxAttempt;
        private String examStatus;
        private String educationLevel;
        private String courseSection;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnswerKeyResponse {
        private Long examId;
        private Map<Long, QuestionAnswerDto> answers;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuestionAnswerDto {
        private Integer correctOption;
        private Integer marks;
        private Integer negativeMarks;
    }
}
