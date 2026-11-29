package com.example.pojo.vo;

import lombok.Data;

/**
 * 员工积分视图对象
 */
@Data
public class EmployeePointsVO {

    private Long employeeId;

    private String realName;

    private String department;

    private Long currentBalance;

    private Long totalEarned;

    private Long totalSpent;

    private Integer rank;
}