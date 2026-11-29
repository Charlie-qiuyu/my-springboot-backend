// UserTaskServiceImpl.java
package com.example.server.service.Impl;

import com.alibaba.fastjson.JSON;
import com.example.common.constant.PointsConstant;
import com.example.common.constant.StatusConstant;
import com.example.common.context.BaseContext;
import com.example.common.exception.BusinessException;
import com.example.common.result.PageResult;
import com.example.pojo.dto.EmployeeDTO;
import com.example.pojo.dto.UserTaskQueryDTO;
import com.example.pojo.dto.UserTaskSubmitDTO;
import com.example.pojo.entity.Employee;
import com.example.pojo.entity.PointsRecord;
import com.example.pojo.entity.PointsTask;
import com.example.pojo.entity.UserTask;
import com.example.pojo.vo.TaskVO;
import com.example.pojo.vo.UserTaskVO;
import com.example.server.mapper.EmployeeMapper;
import com.example.server.mapper.PointsRecordMapper;
import com.example.server.mapper.PointsTaskMapper;
import com.example.server.mapper.UserTaskMapper;
import com.example.server.service.UserTaskService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.apache.catalina.User;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserTaskServiceImpl implements UserTaskService {

    @Autowired
    private UserTaskMapper userTaskMapper;

    @Autowired
    private PointsTaskMapper pointsTaskMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @Override
    public PageResult getAvailableTasks(UserTaskQueryDTO queryDTO) {
        Integer page = queryDTO.getPage();
        Integer pageSize = queryDTO.getPageSize();
        queryDTO.setStatus(StatusConstant.ENABLED);
        PageHelper.startPage(page, pageSize);
        Page<TaskVO> taskPage = userTaskMapper.getAvailableTasks();
        return new PageResult(taskPage.getTotal(), taskPage.getResult());
    }

    @Override
    public PageResult getMyTasks(UserTaskQueryDTO queryDTO) {
        Long employeeId = BaseContext.getCurrentId();
        Integer page = queryDTO.getPage();
        Integer pageSize = queryDTO.getPageSize();
        Integer status = queryDTO.getStatus();

        PageHelper.startPage(page, pageSize);
        Page<UserTaskVO> taskPage = userTaskMapper.getMyTasks(employeeId, status);
        return new PageResult(taskPage.getTotal(), taskPage.getResult());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptTask(Long taskId) {
        Long employeeId = BaseContext.getCurrentId();

        // 1. 检查任务是否存在且可领取
        PointsTask pointsTask = pointsTaskMapper.getByid(taskId);
        if (pointsTask == null || pointsTask.getStatus() != 1) {
            throw new BusinessException("任务不存在或已禁用");
        }

        // 2. 检查是否已领取过（获取所有记录）
        List<UserTask> existingTasks = userTaskMapper.checkUserTask(employeeId, taskId);

        // 过滤出进行中(1)或待审核(2)的任务
        List<UserTask> activeTasks = existingTasks.stream()
                .filter(t -> t.getStatus() == 1 || t.getStatus() == 2)
                .collect(Collectors.toList());

        if (!activeTasks.isEmpty()) {
            throw new BusinessException("您已有进行中或待审核的任务，请勿重复领取");
        }



        // 3. 新任务：创建记录
        UserTask userTask = UserTask.builder()
                .employeeId(employeeId)
                .taskId(taskId)
                .taskName(pointsTask.getTaskName())
                .taskDescription(pointsTask.getTaskDescription())
                .taskType(pointsTask.getTaskType())
                .pointsValue(pointsTask.getPointsValue())
                .status(StatusConstant.APPROVED)
                .acceptTime(LocalDateTime.now())
                .build();

        userTaskMapper.insert(userTask);
    }

    // UserTaskServiceImpl.java - submitTask 方法
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitTask(Long userTaskId, UserTaskSubmitDTO submitDTO) {
        Long employeeId = BaseContext.getCurrentId();

        UserTask userTask = userTaskMapper.getById(userTaskId);
        if (userTask == null || !userTask.getEmployeeId().equals(employeeId)) {
            throw new BusinessException("任务不存在");
        }
        if (userTask.getStatus() != StatusConstant.ENABLED) {
            throw new BusinessException("任务状态不正确，无法提交");
        }

        userTask.setStatus(StatusConstant.Reviewed);
        userTask.setSubmitDescription(submitDTO.getDescription());

        // 将 List 转换为 JSON 字符串存储
        if (submitDTO.getAttachments() != null && !submitDTO.getAttachments().isEmpty()) {
            String attachmentsJson = JSON.toJSONString(submitDTO.getAttachments());
            userTask.setAttachments(attachmentsJson);
        }

        userTask.setSubmitTime(LocalDateTime.now());
        userTask.setUpdateTime(LocalDateTime.now());

        userTaskMapper.update(userTask);
    }

    @Override
    public UserTaskVO getTaskDetail(Long id) {
        return userTaskMapper.getUserTaskById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveTask(Long userTaskId) {
        UserTask userTask = userTaskMapper.getById(userTaskId);
        if (userTask == null || userTask.getStatus() != 2) {
            throw new BusinessException("任务状态不正确");
        }

        // 1. 更新任务状态
        userTask.setStatus(StatusConstant.completed);  // 已完成
        userTask.setCompleteTime(LocalDateTime.now());
        userTask.setUpdateTime(LocalDateTime.now());
        userTaskMapper.update(userTask);

        // 2. 发放积分
        Employee employee = employeeMapper.getById(userTask.getEmployeeId());
        Long beforeBalance = employee.getPointsBalance();
        Long afterBalance = beforeBalance + userTask.getPointsValue();

        employee.setPointsBalance(afterBalance);
        EmployeeDTO employeeDTO = new EmployeeDTO();
        BeanUtils.copyProperties(employee, employeeDTO);
        employeeMapper.update(employeeDTO);

        // 3. 记录积分流水
        PointsRecord record = PointsRecord.builder()
                .employeeId(employee.getId())
                .type(PointsConstant.TYPE_INCOME)
                .points(userTask.getPointsValue())
                .balanceBefore(beforeBalance)
                .balanceAfter(afterBalance)
                .sourceType(PointsConstant.SOURCE_TASK)
                .sourceId(userTask.getTaskId())
                .description("完成任务：【" + userTask.getTaskName() + "】，获得" + userTask.getPointsValue() + "积分")
                .operatorId(BaseContext.getCurrentId())
                .build();
        record.setCreateTime(LocalDateTime.now());
        pointsRecordMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectTask(Long userTaskId, String reason) {
        UserTask userTask = userTaskMapper.getById(userTaskId);
        if (userTask == null || userTask.getStatus() != StatusConstant.Reviewed) {
            throw new BusinessException("任务状态不正确");
        }

        userTask.setStatus(StatusConstant.REJECTED);  // 已驳回
        userTask.setRejectReason(reason);
        userTask.setUpdateTime(LocalDateTime.now());
        userTaskMapper.update(userTask);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTask(Long userTaskId) {
        Long employeeId = BaseContext.getCurrentId();
        UserTask userTask = userTaskMapper.getById(userTaskId);

        if (userTask == null || !userTask.getEmployeeId().equals(employeeId)) {
            throw new BusinessException("任务不存在");
        }
        if (userTask.getStatus() != StatusConstant.APPROVED) {
            throw new BusinessException("只有进行中的任务可以取消");
        }

        userTask.setStatus(StatusConstant.TaskCancel);  // 已取消
        userTask.setUpdateTime(LocalDateTime.now());
        userTaskMapper.update(userTask);
    }

    @Override
    public PageResult getPendingTasks(Integer page, Integer pageSize, String keyword) {
        PageHelper.startPage(page, pageSize);
        Page<UserTaskVO> taskPage = userTaskMapper.getPendingTasks(keyword);
        return new PageResult(taskPage.getTotal(), taskPage.getResult());
    }
}