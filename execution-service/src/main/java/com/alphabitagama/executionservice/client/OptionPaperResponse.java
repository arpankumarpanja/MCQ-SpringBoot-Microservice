package com.alphabitagama.executionservice.client;

import lombok.Data;

@Data
public class OptionPaperResponse {
    private Long id;
    private Integer optionId;
    private String optionText;
    private String optionImageUrl;
}
