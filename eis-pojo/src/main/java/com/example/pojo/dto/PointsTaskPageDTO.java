package com.example.pojo.dto;

import lombok.Builder;
import lombok.Data;

import java.io.StringWriter;

@Data
@Builder
public class PointsTaskPageDTO {

    private Integer page = 1;

    private Integer pageSize = 10;

    private String taskName;

    private Integer taskType;

    private Integer status;


}
