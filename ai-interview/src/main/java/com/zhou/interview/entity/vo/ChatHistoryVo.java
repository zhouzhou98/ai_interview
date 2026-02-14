package com.zhou.interview.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatHistoryVo {
    private Long id;
    private Long appId;

    private String content;

    private Integer chatType;

    private Integer isCompleted;

    private LocalDateTime createdAt;
}
