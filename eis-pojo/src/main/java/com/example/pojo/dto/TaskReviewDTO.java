package com.example.pojo.dto;

import lombok.Data;

@Data
public class TaskReviewDTO {
    private Long id;
    private String reason;  // 驳回理由
}
