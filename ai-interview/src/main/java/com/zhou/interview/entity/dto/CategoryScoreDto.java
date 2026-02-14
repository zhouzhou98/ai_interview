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
public class CategoryScoreDto {
    private String category;
    private BigDecimal score;
    private Integer questionCount;
}
