package com.alphabitagama.executionservice.client;

import lombok.Data;
import java.util.List;

@Data
public class ExamPaperResponse {
    private Long id;
    private String examName;
    private Integer totalMarks;
    private Integer duration;
    private List<QuestionPaperResponse> questions;
}
