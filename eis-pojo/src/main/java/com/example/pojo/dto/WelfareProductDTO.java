package com.example.pojo.dto;

import lombok.Builder;
import lombok.Data;

@Data

public class WelfareProductDTO extends BaseDTO{

    private String ProductName;

    private String productDescription;

    private String productImage;

    private Long pointsPrice;

    private Integer stock;

    private Integer status;

    private String category;

}
