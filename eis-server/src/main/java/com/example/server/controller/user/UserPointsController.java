package com.example.server.controller.user;

import com.example.common.context.BaseContext;
import com.example.common.result.PageResult;
import com.example.common.result.Result;
import com.example.pojo.dto.PointsRecordQueryDTO;
import com.example.pojo.entity.Employee;
import com.example.pojo.entity.PointsRecord;
import com.example.pojo.vo.*;
import com.example.server.mapper.EmployeeMapper;
import com.example.server.service.PointsRecordService;
import com.example.server.service.StatisticsService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user/points")
@Slf4j
public class UserPointsController {

    @Autowired
    private PointsRecordService pointsRecordService;
    @Autowired
    private EmployeeMapper employeeMapper;
    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/statistics")
    @ApiOperation("获取我的积分信息")
    public Result<UserPointStatisticsVO> getMyPoints() {
        log.info("用户端获取我的积分信息");
        Long currentId = BaseContext.getCurrentId();
        Employee employee = employeeMapper.getById(currentId);

        UserPointStatisticsVO vo = pointsRecordService.getUserStatistics();
        UserDepartmentRankVO rank = statisticsService.getUserDepartmentRank(currentId);
        vo.setCurrentBalance(employee.getPointsBalance());
        vo.setRank(rank.getMyRank());
        return Result.success(vo);
    }

    @GetMapping("/records")
    @ApiOperation("获取积分流水")
    public Result<PageResult> getPointsRecords(PointsRecordQueryDTO queryDTO) {
        log.info("用户端获取积分流水: {}", queryDTO);
        Long currentId = BaseContext.getCurrentId();
        queryDTO.setEmployeeId(currentId);
        PageResult pageResult = pointsRecordService.pageQuery(queryDTO);
        return Result.success(pageResult);
    }

    @GetMapping("/source-distribution")
    @ApiOperation("获取积分来源分布")
    public Result<List<Map<String, Object>>> getSourceDistribution() {
        log.info("用户端获取积分来源分布");
        Long currentId = BaseContext.getCurrentId();
        List<Map<String, Object>> distribution = pointsRecordService.getSourceDistribution(currentId);
        return Result.success(distribution);
    }
    @GetMapping("/records/statistics")
    @ApiOperation("获取积分流水统计")
    public Result<UserPointsStatisticsVO> getPointsStatistics(PointsRecordQueryDTO queryDTO) {
        log.info("用户端获取积分流水统计: {}", queryDTO);
        Long currentId = BaseContext.getCurrentId();
        queryDTO.setEmployeeId(currentId);
        UserPointsStatisticsVO statistics = pointsRecordService.getStatisticsByCondition(queryDTO);
        return Result.success(statistics);
    }

    @GetMapping("/my")
    @ApiOperation("获取我的积分信息")
    public Result<UserPointStatisticsVO> getMyPoint() {
        log.info("用户端获取我的积分信息");
        Long currentId = BaseContext.getCurrentId();
        Employee employee = employeeMapper.getById(currentId);

        UserPointStatisticsVO vo = pointsRecordService.getUserStatistics();
        UserDepartmentRankVO rank = statisticsService.getUserDepartmentRank(currentId);
        vo.setCurrentBalance(employee.getPointsBalance());
        vo.setRank(rank.getMyRank());
        return Result.success(vo);
    }

}
