package com.library.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
public class ApiErrorResponse {

    private int status;
    private String code;
    private String message;
    private Instant timestamp;
    private Map<String, String> fieldErrors;
}
