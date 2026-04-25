package com.library.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReaderLoginRequest {

    @NotBlank
    private String username;

    @NotBlank
    private String password;
}
