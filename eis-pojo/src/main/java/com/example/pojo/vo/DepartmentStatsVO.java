package com.example.pojo.vo;

import lombok.Data;

@Data
public class DepartmentStatsVO {

    /**
     * 部门名称
     */
    private String department;

    /**
     * 部门总积分
     */
    private Long totalPoints;

    /**
     * 人均积分
     */
    private Long averagePoints;

    /**
     * 部门员工人数
     */
    private Integer employeeCount;

    /**
     * 我的积分
     */
    private Long myPoints;

    /**
     * 我的排名
     */
    private Integer myRank;
}