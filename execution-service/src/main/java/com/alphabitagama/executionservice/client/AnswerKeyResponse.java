package com.alphabitagama.executionservice.client;

import lombok.Data;
import java.util.Map;

@Data
public class AnswerKeyResponse {
    private Long examId;
    private Map<Long, QuestionAnswerDto> answers;

    @Data
    public static class QuestionAnswerDto {
        private Integer correctOption;
        private Integer marks;
        private Integer negativeMarks;
    }
}
