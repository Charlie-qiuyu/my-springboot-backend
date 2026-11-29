package com.example.pojo.vo;

import lombok.Data;

@Data
public class TaskVO {
    private Long id;
    private String taskName;
    private String taskDescription;
    private Integer taskType;
    private Long pointsValue;
    private String applyDepartment;
    private Integer status;  // 前端显示用：0-可领取
}
