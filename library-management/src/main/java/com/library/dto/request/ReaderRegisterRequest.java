package com.library.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReaderRegisterRequest {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    private String phone;
    private String email;
}
