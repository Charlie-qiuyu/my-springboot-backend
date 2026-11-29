package com.example.pojo.vo;

import lombok.Data;

@Data
public class EmployeeRankVO {

    /**
     * 员工姓名
     */
    private String realName;

    /**
     * 部门
     */
    private String department;

    /**
     * 当前积分
     */
    private Long pointsBalance;

    /**
     * 累计获得积分
     */
    private Long totalEarned;
}