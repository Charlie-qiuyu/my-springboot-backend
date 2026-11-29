package com.example.pojo.vo;

import lombok.Data;

import java.util.List;

@Data
public class PointsTrendVO {

    /**
     * 日期列表
     */
    private List<String> dates;

    /**
     * 收入积分数据
     */
    private List<Long> incomeData;

    /**
     * 支出积分数据
     */
    private List<Long> expenseData;
}