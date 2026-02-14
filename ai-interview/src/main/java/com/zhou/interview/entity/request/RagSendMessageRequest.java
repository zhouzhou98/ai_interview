package com.zhou.interview.entity.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RagSendMessageRequest {
    @NotNull
    private Long appId;

    @NotBlank(message = "问题不能为空")
    private String question;
}
