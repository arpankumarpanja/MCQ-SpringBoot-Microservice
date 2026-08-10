package com.alphabitagama.common.exception;

import com.alphabitagama.common.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.http.HttpStatus;

import java.io.InputStream;

public class CustomErrorDecoder implements ErrorDecoder {
    private final ErrorDecoder defaultErrorDecoder = new Default();
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Override
    public Exception decode(String methodKey, Response response) {
        try (InputStream bodyIs = response.body().asInputStream()) {
            ErrorResponse errorResponse = objectMapper.readValue(bodyIs, ErrorResponse.class);
            return new BaseException(errorResponse.getMessage(), HttpStatus.valueOf(response.status()));
        } catch (Exception e) {
            return defaultErrorDecoder.decode(methodKey, response);
        }
    }
}
