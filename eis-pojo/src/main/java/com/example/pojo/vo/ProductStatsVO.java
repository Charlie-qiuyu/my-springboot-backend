package com.example.pojo.vo;

import lombok.Data;

@Data
public class ProductStatsVO {

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品分类
     */
    private String category;

    /**
     * 兑换次数
     */
    private Integer exchangeCount;

    /**
     * 消耗总积分
     */
    private Long totalPoints;

    /**
     * 剩余库存
     */
    private Integer remainingStock;
}