package com.example.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsTask extends BaseEntity{

    private String taskName;

    private String taskDescription;

    private Integer taskType; // 1-日常任务，2-临时任务，3-创新任务

    private Long pointsValue; // 奖励积分

    private Integer status; // 1-启用，0-禁用

    private String applyDepartment; // 适用部门


}
