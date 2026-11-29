package com.example.server.controller.admin;

import com.example.common.result.PageResult;
import com.example.common.result.Result;
import com.example.pojo.dto.PointsTaskDTO;
import com.example.pojo.dto.PointsTaskPageDTO;
import com.example.server.service.PointsTaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/task")
@Slf4j
@Api(tags = "积分任务")
public class PointsTaskController {

    @Autowired
    private PointsTaskService pointsTaskService;

    /**
     * 分页查询
     * @param page
     * @param pageSize
     * @param taskName
     * @param taskType
     * @param status
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("分页查询")
    public Result<PageResult> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String taskName,
                                   @RequestParam(required = false) Integer taskType,
                                   @RequestParam(required = false) Integer status
    ) {
        PointsTaskPageDTO pointsTaskPageDTO=PointsTaskPageDTO.builder()
                .page(page)
                .pageSize(pageSize)
                .taskName(taskName)
                .taskType(taskType)
                .status(status)
                .build();

        PageResult pageResult= pointsTaskService.list(pointsTaskPageDTO);

        return Result.success(pageResult);
    }

    /**
     * 任务编辑
     * @param pointsTaskDTO
     * @return
     */
    @PutMapping
    @ApiOperation("任务编辑")
    public Result update(@RequestBody PointsTaskDTO pointsTaskDTO){
        pointsTaskService.update(pointsTaskDTO);
        return Result.success();
    }

    /**
     * 新增任务
     * @param pointsTaskDTO
     * @return
     */
    @PostMapping
    @ApiOperation("新增任务")
    public Result add(@RequestBody PointsTaskDTO pointsTaskDTO){
        pointsTaskService.add(pointsTaskDTO);
        return Result.success();
    }

    /**删除任务
     * @param id
     * @return
     */

    @DeleteMapping("/{id}")
    @ApiOperation("删除任务")
    public Result delete(@PathVariable Long id){
        pointsTaskService.delete(id);
        return Result.success();
    }

    /**
     * 修改任务状态
     */
    @PutMapping("/status/{id}")
    @ApiOperation("更改任务状态")
    public Result status(@PathVariable Long id){
        pointsTaskService.status(id);
        return Result.success();
    }
}