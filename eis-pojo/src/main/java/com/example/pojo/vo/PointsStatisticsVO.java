package com.example.pojo.vo;

import lombok.Data;

/**
 * 积分统计VO
 */
@Data
public class PointsStatisticsVO {
    private Long totalGranted;    // 总发放积分
    private Long totalConsumed;   // 总消耗积分
    private Long totalBalance;    // 当前总积分

}
