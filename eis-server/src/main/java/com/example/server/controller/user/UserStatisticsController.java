package com.example.server.controller.user;

import com.example.common.context.BaseContext;
import com.example.common.result.Result;
import com.example.pojo.vo.*;
import com.example.server.service.StatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController("userStatisticsController")
@RequestMapping("/user/statistics")
@Api(tags = "用户端统计接口")
public class UserStatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/points-trend")
    @ApiOperation("获取个人积分趋势")
    public Result<Map<String, Object>> getPointsTrend(@RequestParam String range) {
        Long currentId = BaseContext.getCurrentId();
        Map<String, Object> trend = statisticsService.getUserPointsTrend(currentId, range);
        return Result.success(trend);
    }

    @GetMapping("/department-rank")
    @ApiOperation("获取个人在所在部门的排名")
    public Result<UserDepartmentRankVO> getDepartmentRank() {
        Long currentId = BaseContext.getCurrentId();
        UserDepartmentRankVO rank = statisticsService.getUserDepartmentRank(currentId);
        return Result.success(rank);
    }


}
