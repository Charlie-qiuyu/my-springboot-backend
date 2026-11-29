package com.example.pojo.dto;

import lombok.Data;

/**
 * 兑换请求DTO
 */
@Data
public class ExchangeDTO {

    private Long productId;
    private Integer quantity;
    private String receiverName;    // 收货人姓名
    private String receiverPhone;   // 联系电话
    private String receiverAddress; // 收货地址
    private String remark;          // 备注
}