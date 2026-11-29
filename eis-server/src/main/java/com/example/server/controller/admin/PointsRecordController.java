package com.example.server.controller.admin;

import com.example.common.result.PageResult;
import com.example.common.result.Result;
import com.example.pojo.dto.PointsGrantDTO;
import com.example.pojo.dto.PointsRecordQueryDTO;
import com.example.pojo.vo.PointsStatisticsVO;
import com.example.server.service.PointsRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/points")
@Api(tags = "管理端积分接口")
public class PointsRecordController {

    @Autowired
    private PointsRecordService pointsRecordService;

    /**
     * 分页查询积分流水
     */
    @GetMapping("/record/list")
    @ApiOperation("分页查询积分流水")
    public Result<PageResult> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sourceType,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {

        PointsRecordQueryDTO queryDTO = new PointsRecordQueryDTO();
        queryDTO.setPage(page);
        queryDTO.setPageSize(pageSize);
        queryDTO.setKeyword(keyword);
        queryDTO.setSourceType(sourceType);
        queryDTO.setType(type);
        queryDTO.setStartTime(startTime);
        queryDTO.setEndTime(endTime);

        PageResult pageResult = pointsRecordService.pageQuery(queryDTO);
        return Result.success(pageResult);
    }

    /**
     * 获取积分统计
     */
    @GetMapping("/statistics")
    @ApiOperation("获取积分统计")
    public Result<PointsStatisticsVO> getStatistics() {
        PointsStatisticsVO statistics = pointsRecordService.getStatistics();
        return Result.success(statistics);
    }

    /**
     * 手动发放积分
     */
    @PostMapping("/grant")
    @ApiOperation("手动发放积分")
    public Result<String> grantPoints(@RequestBody PointsGrantDTO grantDTO) {
        pointsRecordService.grantPoints(grantDTO);
        return Result.success();
    }
}
