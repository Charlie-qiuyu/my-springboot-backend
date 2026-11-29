package com.example.pojo.vo;

import lombok.Data;

/**
 * 部门积分VO
 */
@Data
public class DepartmentPointsVO {

    private String department;

    private Long totalPoints;

    private Long averagePoints;

    private Integer employeeCount;
}