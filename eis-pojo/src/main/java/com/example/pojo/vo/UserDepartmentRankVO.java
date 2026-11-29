package com.example.pojo.vo;

import lombok.Data;
import java.util.List;

@Data
public class UserDepartmentRankVO {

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
     * 部门人数
     */
    private Integer employeeCount;

    /**
     * 我的积分
     */
    private Long myPoints;

    /**
     * 我的排名（在部门内）
     */
    private Integer myRank;

    /**
     * 部门内员工排名列表
     */
    private List<DepartmentEmployeeRankVO> rankList;
}