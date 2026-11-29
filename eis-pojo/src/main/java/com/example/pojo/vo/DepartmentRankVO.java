package com.example.pojo.vo;

import lombok.Data;

@Data
public class DepartmentRankVO {

    /**
     * 部门名称
     */
    private String department;

    /**
     * 总积分
     */
    private Long totalPoints;

    /**
     * 人均积分
     */
    private Long averagePoints;

    /**
     * 员工人数
     */
    private Integer employeeCount;
}