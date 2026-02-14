package com.zhou.interview.entity.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class KnowledgeSendMessageRequest {

    @NotBlank(message = "问题不能为空")
    private String question;

    @NotBlank(message = "至少选择一个知识库")
    private List<Long> knowledgeIds;
}
