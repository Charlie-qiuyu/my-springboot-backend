package com.example.pojo.dto;


import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分任务DTO - 用于接收前端参数
 */
@Data
public class PointsTaskDTO extends BaseDTO{

    private Long id;

    private String taskName;

    private String taskDescription;

    private Integer taskType;

    private Long pointsValue;

    private String applyDepartment;

    private Integer status;


}
