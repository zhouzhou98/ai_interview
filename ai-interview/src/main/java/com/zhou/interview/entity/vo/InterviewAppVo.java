package com.zhou.interview.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InterviewAppVo {
    private Long id;
    private Long appId;
    private Long resumeId;
    private String resumeText;
    private Integer totalQuestion;
    private Integer currentQuestionIndex;
    private Integer status;
    private List<InterviewQuestionVo> questions;
}
