package com.example.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户任务实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserTask {

    private Long id;

    private Long employeeId;      // 员工ID

    private Long taskId;          // 任务ID

    private String taskName;      // 任务名称

    private String taskDescription; // 任务描述

    private Integer taskType;     // 任务类型

    private Long pointsValue;     // 奖励积分

    private Integer status;       // 状态：1-进行中，2-待审核，3-已完成，4-已驳回

    private String submitDescription; // 提交描述

    private String attachments;   // 附件（JSON格式）

    private String RejectReason;  //拒绝理由

    private LocalDateTime acceptTime;  // 领取时间

    private LocalDateTime submitTime;  // 提交时间

    private LocalDateTime completeTime; // 完成时间

    private LocalDateTime createTime;   // 创建时间

    private LocalDateTime updateTime;   // 更新时间
}