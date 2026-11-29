package com.example.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("exchange_order")
public class ExchangeOrder extends  BaseEntity {

    private String orderNo;

    private String realName;

    private Long employeeId;

    private Long productId;

    private String productName;

    private String productImage;

    private String productSpec;

    private Long pointsCost;

    private Integer quantity;

    private Long totalPoints;

    private Integer status;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    private LocalDateTime exchangeTime;

    private LocalDateTime deliveryTime;

    private LocalDateTime completeTime;

    private String remark;

}