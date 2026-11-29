// 用户端任务Controller
package com.example.server.controller.user;

import com.example.common.result.PageResult;
import com.example.common.result.Result;
import com.example.pojo.dto.UserTaskQueryDTO;
import com.example.pojo.dto.UserTaskSubmitDTO;
import com.example.pojo.vo.UserTaskVO;
import com.example.server.service.UserTaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/task")
@Api(tags = "用户端任务接口")
@Slf4j
public class UserTaskController {

    @Autowired
    private UserTaskService userTaskService;

    @GetMapping("/available")
    @ApiOperation("获取可领取的任务列表")
    public Result<PageResult> getAvailableTasks(UserTaskQueryDTO queryDTO) {
        log.info("获取可领取任务列表: {}", queryDTO);
        PageResult result = userTaskService.getAvailableTasks(queryDTO);
        return Result.success(result);
    }

    @GetMapping("/my")
    @ApiOperation("获取我的任务列表")
    public Result<PageResult> getMyTasks(UserTaskQueryDTO queryDTO) {
        log.info("获取我的任务列表: {}", queryDTO);
        PageResult result = userTaskService.getMyTasks(queryDTO);
        return Result.success(result);
    }

    @PostMapping("/accept/{taskId}")
    @ApiOperation("领取任务")
    public Result acceptTask(@PathVariable Long taskId) {
        log.info("领取任务: taskId={}", taskId);
        userTaskService.acceptTask(taskId);
        return Result.success();
    }

    @PostMapping("/submit/{userTaskId}")
    @ApiOperation("提交任务")
    public Result submitTask(@PathVariable Long userTaskId, @RequestBody UserTaskSubmitDTO submitDTO) {
        log.info("提交任务: userTaskId={}", userTaskId);
        userTaskService.submitTask(userTaskId, submitDTO);
        return Result.success();
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("获取任务详情")
    public Result<UserTaskVO> getTaskDetail(@PathVariable Long id) {
        log.info("获取任务详情: id={}", id);
        UserTaskVO detail = userTaskService.getTaskDetail(id);
        return Result.success(detail);
    }

    @PutMapping("/cancel/{userTaskId}")
    @ApiOperation("取消任务")
    public Result cancelTask(@PathVariable Long userTaskId) {
        log.info("取消任务: userTaskId={}", userTaskId);
        userTaskService.cancelTask(userTaskId);
        return Result.success();
    }
}