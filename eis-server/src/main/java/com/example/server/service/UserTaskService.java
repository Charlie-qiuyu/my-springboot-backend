// UserTaskService.java
package com.example.server.service;

import com.example.common.result.PageResult;

import com.example.pojo.dto.UserTaskQueryDTO;
import com.example.pojo.dto.UserTaskSubmitDTO;
import com.example.pojo.vo.TaskVO;
import com.example.pojo.vo.UserTaskVO;
import org.apache.catalina.User;

public interface UserTaskService {

    // 获取可领取的任务列表
    PageResult getAvailableTasks(UserTaskQueryDTO queryDTO);

    // 获取我的任务列表
    PageResult getMyTasks(UserTaskQueryDTO queryDTO);

    // 领取任务
    void acceptTask(Long taskId);

    // 提交任务
    void submitTask(Long userTaskId, UserTaskSubmitDTO submitDTO);

    // 获取任务详情
    UserTaskVO getTaskDetail(Long id);

    // 审核通过
    void approveTask(Long userTaskId);

    // 审核驳回
    void rejectTask(Long userTaskId, String reason);

    // 取消任务（用户端）
    void cancelTask(Long userTaskId);

    // 获取待审核任务列表（管理端）
    PageResult getPendingTasks(Integer page, Integer pageSize, String keyword);
}