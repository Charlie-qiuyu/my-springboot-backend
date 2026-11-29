package com.example.pojo.dto;

import lombok.Data;

@Data
public class UserTaskQueryDTO {
    private Integer page = 1;
    private Integer pageSize = 10;
    private Integer status;
    private Long employeeId;
}