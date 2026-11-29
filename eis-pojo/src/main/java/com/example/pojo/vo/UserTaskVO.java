package com.example.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户任务视图对象
 */
@Data
public class UserTaskVO {

    private Long id;

    private Long taskId;

    private String taskName;

    private String taskDescription;

    private Integer taskType;

    private Long pointsValue;

    private String applyDepartment;

    private Integer status;  // 0-可领取，1-进行中，2-待审核，3-已完成

    private String submitDescription;

    private String rejectReason;  //拒绝理由

    private String attachments;

    private String employeeName;  // 员工姓名（用于管理端）

    private String employeeUsername;  // ✅ 添加：员工工号

    private String department;  // ✅ 添加：员工部门

    private LocalDateTime acceptTime;

    private LocalDateTime submitTime;

    private LocalDateTime completeTime;

    // 提供解析后的附件列表（方便前端使用）
    private List<String> attachmentList;
}