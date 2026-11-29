package com.example.pojo.vo;

import lombok.Data;

@Data
public class CoreMetricsVO {

    /**
     * 活跃员工数
     */
    private Long activeEmployees;

    /**
     * 总积分发放
     */
    private Long totalPoints;

    /**
     * 兑换订单数
     */
    private Long totalOrders;

    /**
     * 兑换商品数
     */
    private Long exchangedProducts;

    /**
     * 活跃员工增长率
     */
    private Double employeeTrend;

    /**
     * 积分发放增长率
     */
    private Double pointsTrend;

    /**
     * 订单增长率
     */
    private Double orderTrend;

    /**
     * 商品兑换增长率
     */
    private Double productTrend;
}