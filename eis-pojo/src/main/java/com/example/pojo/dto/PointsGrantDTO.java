package com.example.pojo.dto;

import lombok.Data;

/**
 * 积分发放DTO
 */
@Data
public class PointsGrantDTO {

    private Long employeeId;      // 员工ID
    private Long points;          // 积分数量
    private String sourceType;    // 来源类型
    private String description;   // 发放说明
}