package com.zhou.interview.entity.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateAppRequest {
    @NotEmpty(message = "至少选择一个知识库")
    private List<Long> knowledgeIds;

    private String title;
}
