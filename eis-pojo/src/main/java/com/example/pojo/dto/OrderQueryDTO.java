package com.example.pojo.dto;

import lombok.Data;

@Data
public class OrderQueryDTO {
    private Integer page = 1;
    private Integer pageSize = 10;
    private String keyword;      // 订单号/商品名称/收货人
    private Integer status;      // 订单状态
    private String startTime;    // 开始时间
    private String endTime;      // 结束时间
}