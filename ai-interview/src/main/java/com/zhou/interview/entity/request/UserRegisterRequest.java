package com.zhou.interview.entity.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserRegisterRequest {
    @NotNull
    private String username;

    @NotNull
    private String password;

    @NotNull
    private String checkPassword;
}
