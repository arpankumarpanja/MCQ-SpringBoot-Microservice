package com.alphabitagama.executionservice.client;

import lombok.Data;

@Data
public class ExamMetadataDto {
    private Long id;
    private String title;
    private Integer duration;
    private Integer maxAttempt;
    private String examStatus;
    private String publishAnswer;
    private String educationLevel;
}
