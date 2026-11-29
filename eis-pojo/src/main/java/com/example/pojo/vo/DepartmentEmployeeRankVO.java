package com.example.pojo.vo;

import lombok.Data;

@Data
public class DepartmentEmployeeRankVO {

    /**
     * 员工姓名
     */
    private String realName;

    /**
     * 积分余额
     */
    private Long pointsBalance;

    /**
     * 排名
     */
    private Integer rank;

    /**
     * 是否是我自己
     */
    private Boolean isMe;
}