package com.zhou.interview.entity.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateInterviewAppRequest {

    @Min(value = 3, message = "题目数量最少3题")
    @Max(value = 20, message = "题目数量最多20题")
    private Integer questionCount;

    @NotNull(message = "简历ID不能为空")
    private Long resumeId;

    private Boolean forceCreate;
}
