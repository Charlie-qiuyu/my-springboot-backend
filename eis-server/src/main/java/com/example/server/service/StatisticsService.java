package com.example.server.service;

import com.example.pojo.vo.*;

import java.util.List;
import java.util.Map;

public interface StatisticsService {

    /**
     * 获取核心指标
     */
    CoreMetricsVO getCoreMetrics(String timeRange);

    /**
     * 获取积分趋势
     * @param range
     * @return
     */
    PointsTrendVO getPointsTrend(String range);

    /**
     * 资源来源分布
     * @param timeRange
     * @return
     */
    List<SourceDistributionVO> getPointsSourceDistribution(String timeRange);

    /**
     * 部门积分排名
     * @param timeRange
     * @return
     */
    List<DepartmentRankVO> getDepartmentRank(String timeRange);

    /**
     * 员工积分排名
     * @param timeRange
     * @param limit
     * @return
     */
    List<EmployeeRankVO> getEmployeeRank(String timeRange, Integer limit);

    /**
     * 商品兑换统计
     * @param timeRange
     * @return
     */
    List<ProductStatsVO> getProductStats(String timeRange);

    /**
     * 获取个人积分趋势
     * @param currentId
     * @param range
     * @return
     */
    Map<String, Object> getUserPointsTrend(Long currentId, String range);

    /**
     * 获取个人在所在部门的排名
     */
    UserDepartmentRankVO getUserDepartmentRank(Long employeeId);}
