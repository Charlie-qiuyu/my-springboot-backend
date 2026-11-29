package com.example.server.controller.admin;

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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/statistics")
@Api(tags = "管理端统计接口")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取核心指标
     */
    @GetMapping("/core-metrics")
    @ApiOperation("获取核心指标")
    public Result<CoreMetricsVO> getCoreMetrics(@RequestParam String timeRange) {
        CoreMetricsVO metrics = statisticsService.getCoreMetrics(timeRange);
        return Result.success(metrics);
    }

    /**
     * 获取积分趋势
     * @param range
     * @return
     */
    @GetMapping("/points-trend")
    @ApiOperation("获取积分趋势")
    public Result<PointsTrendVO> getPointsTrend(@RequestParam String range) {
        PointsTrendVO trend = statisticsService.getPointsTrend(range);
        return Result.success(trend);
    }

    @GetMapping("/source-distribution")
    @ApiOperation("获取积分来源分布")
    public Result<List<SourceDistributionVO>> getPointsSourceDistribution(@RequestParam String timeRange) {
        List<SourceDistributionVO> distribution = statisticsService.getPointsSourceDistribution(timeRange);
        return Result.success(distribution);
    }

    @GetMapping("/department-rank")
    @ApiOperation("获取部门排名")
    public Result<List<DepartmentRankVO>> getDepartmentRank(@RequestParam String timeRange) {
        List<DepartmentRankVO> rank = statisticsService.getDepartmentRank(timeRange);
        return Result.success(rank);
    }

    @GetMapping("/employee-rank")
    @ApiOperation("获取员工排名")
    public Result<List<EmployeeRankVO>> getEmployeeRank(
            @RequestParam String timeRange,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<EmployeeRankVO> rank = statisticsService.getEmployeeRank(timeRange, limit);
        return Result.success(rank);
    }

    @GetMapping("/product-stats")
    @ApiOperation("获取商品兑换统计")
    public Result<List<ProductStatsVO>> getProductStats(@RequestParam String timeRange) {
        List<ProductStatsVO> stats = statisticsService.getProductStats(timeRange);
        return Result.success(stats);
    }
}
