package com.example.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分流水VO
 */
@Data
public class PointsRecordVO {

    private Long id;

    private String type; // 收入/支出

    private Long points;

    private Long balanceAfter;

    private String description;

    private LocalDateTime createTime;
}