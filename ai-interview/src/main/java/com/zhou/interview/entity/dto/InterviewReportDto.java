package com.zhou.interview.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InterviewReportDto {
    private Long appResultId;
    private Integer totalQuestion;
    private BigDecimal overallScore;
    private List<CategoryScoreDto> categoryScore;
    private List<QuestionEvaluationDto> questionDetail;
    private String overallFeedback;
    private List<String> strength;
    private List<String> improvement;
    private List<ReferenceAnswerDto> referenceAnswer;
}
