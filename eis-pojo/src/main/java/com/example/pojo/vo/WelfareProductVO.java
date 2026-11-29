// WelfareProductVO.java
package com.example.pojo.vo;

import lombok.Data;

@Data
public class WelfareProductVO {
    private Long id;
    private String productName;
    private String productImage;
    private String productDescription;
    private Long pointsPrice;
    private Integer stock;
    private String category;
    private Integer status;
}