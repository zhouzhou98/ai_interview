package com.zhou.interview.entity.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateAppRequest {
    @NotNull
    private Long appId;

    @NotEmpty
    private String title;
}
