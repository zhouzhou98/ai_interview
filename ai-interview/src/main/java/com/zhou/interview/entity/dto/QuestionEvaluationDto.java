package com.zhou.interview.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QuestionEvaluationDto {
    private Integer questionIndex;
    private String question;
    private String category;
    private String userAnswer;
    private BigDecimal score;
    private String feedback;
}
