package com.example.pojo.dto;

import lombok.Data;

@Data
public class PageQueryDTO {

    private Integer page = 1;

    private Integer pageSize = 10;

    private String keyword;

    private Integer status;

    private String role;

    private String department;

    private String startTime;

    private String endTime;
}