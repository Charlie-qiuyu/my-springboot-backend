package com.example.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 福利商品实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WelfareProduct extends BaseEntity{

    private String productName;

    private String productImage;

    private String productDescription;

    private Long pointsPrice; // 积分价格

    private Integer stock; // 库存

    private String category; // 商品类别：实物/虚拟/假期等

    private Integer status; // 1-上架，0-下架

    private Integer version;
}
