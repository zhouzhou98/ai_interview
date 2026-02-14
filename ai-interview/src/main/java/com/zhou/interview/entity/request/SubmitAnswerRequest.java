package com.zhou.interview.entity.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubmitAnswerRequest {

    @NotNull(message = "问题索引不能为空")
    @Min(value = 0, message = "问题索引无效")
    private Integer questionIndex;

    @NotBlank(message = "答案不能为空")
    private String answer;
}
