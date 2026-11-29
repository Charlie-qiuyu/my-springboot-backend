package com.example.server.controller.admin;

import com.example.common.result.PageResult;
import com.example.common.result.Result;
import com.example.pojo.dto.TaskReviewDTO;
import com.example.server.service.UserTaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/task/review")
@Api(tags = "管理端任务审核")
@Slf4j
public class TaskReviewController {

    @Autowired
    private UserTaskService userTaskService;

    @GetMapping("/pending")
    @ApiOperation("获取待审核任务列表")
    public Result<PageResult> getPendingTasks(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        log.info("获取待审核任务列表");
        PageResult result = userTaskService.getPendingTasks(page, pageSize, keyword);
        return Result.success(result);
    }

    @PutMapping("/approve/{id}")
    @ApiOperation("审核通过")
    public Result approve(@PathVariable Long id) {
        log.info("审核通过: id={}", id);
        userTaskService.approveTask(id);
        return Result.success();
    }

    @PutMapping("/reject/{id}")
    @ApiOperation("审核驳回")
    public Result reject(@PathVariable Long id, @RequestBody TaskReviewDTO reviewDTO) {
        log.info("审核驳回: id={}, reason={}", id, reviewDTO.getReason());
        userTaskService.rejectTask(id, reviewDTO.getReason());
        return Result.success();
    }
}