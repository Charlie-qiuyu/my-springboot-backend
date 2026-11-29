package com.example.pojo.dto;

import lombok.Data;

/**
 * 积分查询DTO
 */
@Data
public class PointsRecordQueryDTO
{
    private Integer page = 1;
    private Integer pageSize = 10;
    private String keyword;      // 员工姓名/工号
    private String sourceType;   // 来源类型
    private Integer type;        // 类型：1-收入，2-支出
    private String startTime;    // 开始时间
    private String endTime;      // 结束时间
    private Long employeeId; //用户id

}
