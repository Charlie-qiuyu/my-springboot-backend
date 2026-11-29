package com.example.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExchangeOrderVO {

    private String orderNo;

    private String realName;

    private String productName;

    private Long employeeId;

    private String productImage;

    private Integer quantity;

    private LocalDateTime createTime;

    private String receiverName;

    private String receiverAddress;

    private String remark;

    private Long totalPoints;

    private Integer status;

    private LocalDateTime exchangeTime;

    private String receiverPhone;

}
