package com.example.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 积分流水实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsRecord extends BaseEntity{
    private String realName;

    private Long employeeId;

    private Integer type; // 1-收入，2-支出

    private Long points; // 变动积分

    private Long balanceBefore;

    private Long balanceAfter; // 变动后余额

    private String sourceType; // 来源类型：TASK, EXCHANGE, REWARD等

    private Long sourceId; // 来源ID

    private String description; // 描述

    private Long operatorId;
}
