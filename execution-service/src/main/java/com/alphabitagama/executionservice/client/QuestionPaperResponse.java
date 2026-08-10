package com.alphabitagama.executionservice.client;

import lombok.Data;
import java.util.List;

@Data
public class QuestionPaperResponse {
    private Long id;
    private String questionText;
    private String questionImageUrl;
    private Integer marks;
    private Integer negativeMarks;
    private List<OptionPaperResponse> options;
}
