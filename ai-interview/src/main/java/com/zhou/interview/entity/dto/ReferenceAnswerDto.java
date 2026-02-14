package com.zhou.interview.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReferenceAnswerDto {
    private Integer questionIndex;
    private String question;
    private String referenceAnswer;
    private List<String> keyPoint;
}
