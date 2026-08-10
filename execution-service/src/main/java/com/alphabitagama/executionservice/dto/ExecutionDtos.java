package com.alphabitagama.executionservice.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.Map;

public class ExecutionDtos {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StartResponse {
        private String status; // "success" or "exists"
        private Long resultId;
        private Long examId;
    }

    @Data
    public static class SyncRequest {
        private Long resultId;
        private Long examId;
        private Map<Long, Integer> answers; // questionId -> optionId
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SyncResponse {
        private String status; // "active" or "time_over"
        private Long remainingTime;
        private Integer savedCount;
    }

    @Data
    public static class SubmitRequest {
        private Long resultId;
        private Map<Long, Integer> answers; // Final answers at submit time
        private Long examId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SyncMessage {
        private Long resultId;
        private Long studentId;
        private Long examId;
        private Map<Long, Integer> answers;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmitMessage {
        private Long resultId;
        private Map<Long, Integer> answers;
        private Long studentId;
        private Long examId;
    }
}
