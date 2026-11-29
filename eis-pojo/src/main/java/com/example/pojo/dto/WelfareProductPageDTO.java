package com.example.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WelfareProductPageDTO {

    private Integer page = 1;

    private Integer pageSize = 10;

    private String  ProductName;

    private String category;

    private Integer status;
}
