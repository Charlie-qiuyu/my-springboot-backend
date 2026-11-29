package com.example.server.service.Impl;

import com.example.common.constant.PointsConstant;
import com.example.pojo.entity.Employee;
import com.example.pojo.vo.*;
import com.example.server.mapper.EmployeeMapper;
import com.example.server.mapper.ExchangeOrderMapper;
import com.example.server.mapper.PointsRecordMapper;
import com.example.server.mapper.WelfareProductMapper;
import com.example.server.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @Autowired
    private ExchangeOrderMapper exchangeOrderMapper;

    @Autowired
    private WelfareProductMapper welfareProductMapper;

    @Override
    public CoreMetricsVO getCoreMetrics(String timeRange) {
        CoreMetricsVO metrics = new CoreMetricsVO();

        // 获取当前时间作为结束时间
        LocalDateTime endTime = LocalDateTime.now();
        // 根据 timeRange 计算开始时间
        LocalDateTime startTime = getStartTimeByRange(timeRange);

        // 确保开始时间是当天 00:00:00，结束时间是当天 23:59:59
        startTime = startTime.with(LocalTime.MIN);
        endTime = endTime.with(LocalTime.MAX);

        // 1. 活跃员工数
        Long activeEmployees = pointsRecordMapper.selectActive(startTime, endTime);
        metrics.setActiveEmployees(safeValue(activeEmployees));

        // 2. 总积分发放
        Integer typeIncome = PointsConstant.TYPE_INCOME;
        Long totalPoints = pointsRecordMapper.getTotalPoints(startTime, endTime, typeIncome);
        metrics.setTotalPoints(safeValue(totalPoints));

        // 3. 总订单数
        Long totalOrders = exchangeOrderMapper.getTotlOrders(startTime, endTime);
        metrics.setTotalOrders(safeValue(totalOrders));

        // 4. 兑换商品数
        Long exchangedProducts = exchangeOrderMapper.getExchangedProducts(startTime, endTime);
        metrics.setExchangedProducts(safeValue(exchangedProducts));

        // 5. 计算趋势（上一期）
        LocalDateTime previousStart = getPreviousStartTime(startTime, endTime);
        LocalDateTime previousEnd = startTime;

        // 上一期活跃员工
        Long previousActiveEmployees = pointsRecordMapper.selectActive(previousStart, previousEnd);
        metrics.setEmployeeTrend(calculateTrend(activeEmployees, previousActiveEmployees));

        // 上一期总积分
        Long previousTotalPoints = pointsRecordMapper.getTotalPoints(previousStart, previousEnd, typeIncome);
        metrics.setPointsTrend(calculateTrend(totalPoints, previousTotalPoints));

        // 上一期总订单
        Long previousOrders = exchangeOrderMapper.getTotlOrders(previousStart, previousEnd);
        metrics.setOrderTrend(calculateTrend(totalOrders, previousOrders));

        // 上一期兑换商品数
        Long previousExchangedProducts = exchangeOrderMapper.getExchangedProducts(previousStart, previousEnd);
        metrics.setProductTrend(calculateTrend(exchangedProducts, previousExchangedProducts));

        return metrics;
    }

    /**
     * 获取积分趋势
     * @param range
     * @return
     */
    @Override
    public PointsTrendVO getPointsTrend(String range) {
        PointsTrendVO trend = new PointsTrendVO();
        List<String> dates = new ArrayList<>();
        List<Long> incomeData = new ArrayList<>();
        List<Long> expenseData = new ArrayList<>();

        // 获取当前时间作为结束时间
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime;
        int points;
        DateTimeFormatter formatter;

        switch (range) {
            case "week":
                points = 7;
                startTime = endTime.minusDays(6);
                formatter = DateTimeFormatter.ofPattern("MM/dd");
                break;
            case "month":
                points = 30;
                startTime = endTime.minusDays(29);
                formatter = DateTimeFormatter.ofPattern("MM/dd");
                break;
            case "year":
                points = 12;
                startTime = endTime.minusMonths(11);
                formatter = DateTimeFormatter.ofPattern("yyyy-MM");
                break;
            case "quarter":
                points = 3;
                startTime = endTime.minusMonths(2);
                formatter = DateTimeFormatter.ofPattern("yyyy-MM");
                break;
            default:
                points = 30;
                startTime = endTime.minusDays(29);
                formatter = DateTimeFormatter.ofPattern("MM/dd");
        }

        startTime = startTime.with(LocalTime.MIN);

        for (int i = 0; i < points; i++) {
            LocalDateTime periodStart;
            LocalDateTime periodEnd;

            if (range.equals("year") || range.equals("quarter")) {
                // 按月统计：当前月的第一天 00:00:00 到最后一天 23:59:59
                LocalDateTime currentMonth = startTime.plusMonths(i);
                periodStart = currentMonth.withDayOfMonth(1).with(LocalTime.MIN);
                periodEnd = currentMonth.withDayOfMonth(currentMonth.toLocalDate().lengthOfMonth())
                        .with(LocalTime.MAX);
                dates.add(currentMonth.format(formatter));
            } else {
                // 按天统计
                LocalDateTime currentDay = startTime.plusDays(i);
                periodStart = currentDay.with(LocalTime.MIN);
                periodEnd = currentDay.with(LocalTime.MAX);
                dates.add(currentDay.format(formatter));
            }

            // 获取收入积分
            Integer typeIncome = PointsConstant.TYPE_INCOME;
            Long income = pointsRecordMapper.getTotalPoints(periodStart, periodEnd, typeIncome);
            incomeData.add(safeValue(income));

            // 获取支出积分
            Integer typeExpense = PointsConstant.TYPE_EXPENSE;
            Long expense = pointsRecordMapper.getTotalPoints(periodStart, periodEnd, typeExpense);
            expenseData.add(safeValue(expense));
        }

        trend.setDates(dates);
        trend.setIncomeData(incomeData);
        trend.setExpenseData(expenseData);

        return trend;
    }

    /**
     * 获取积分来源分布
     * @param timeRange 时间范围（week、month、quarter、year）
     * @return 积分来源分布列表
     */
    @Override
    public List<SourceDistributionVO> getPointsSourceDistribution(String timeRange) {
        List<SourceDistributionVO> distribution = new ArrayList<>();

        // 获取当前时间作为结束时间
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = getStartTimeByRange(timeRange);

        // 确保开始时间是当天 00:00:00，结束时间是当天 23:59:59
        startTime = startTime.with(LocalTime.MIN);
        endTime = endTime.with(LocalTime.MAX);

        // 获取收入积分并按来源类型分组统计
        Integer typeIncome = PointsConstant.TYPE_INCOME;
        List<Map<String, Object>> sourceList = pointsRecordMapper.getPointsSourceDistribution(startTime, endTime, typeIncome);

        if (sourceList != null) {
            for (Map<String, Object> item : sourceList) {
                SourceDistributionVO vo = new SourceDistributionVO();
                vo.setName((String) item.get("sourceType"));
                vo.setValue(safeToLong(item.get("totalPoints")));
                distribution.add(vo);
            }
        }

        // 按积分值降序排序
        distribution.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));

        return distribution;
    }

    /**
     * 安全转换为 Long 类型
     * @param obj 待转换的对象
     * @return Long 值
     */
    private Long safeToLong(Object obj) {
        if (obj == null) {
            return 0L;
        }
        if (obj instanceof BigDecimal) {
            return ((BigDecimal) obj).longValue();
        }
        if (obj instanceof Long) {
            return (Long) obj;
        }
        if (obj instanceof Integer) {
            return ((Integer) obj).longValue();
        }
        if (obj instanceof String) {
            try {
                return Long.parseLong((String) obj);
            } catch (NumberFormatException e) {
                return 0L;
            }
        }
        return 0L;
    }

    /**
     * 获取部门积分排名
     */
    @Override
    public List<DepartmentRankVO> getDepartmentRank(String timeRange) {
        List<DepartmentRankVO> rank = new ArrayList<>();

        // 获取所有部门及其积分统计
        List<Map<String, Object>> deptStats = employeeMapper.getDepartmentPointsStats();

        if (deptStats != null) {
            for (Map<String, Object> item : deptStats) {
                DepartmentRankVO vo = new DepartmentRankVO();
                vo.setDepartment((String) item.get("department"));
                // 使用 safeToLong 进行类型转换
                vo.setTotalPoints(safeToLong(item.get("totalPoints")));
                vo.setAveragePoints(safeToLong(item.get("averagePoints")));

                // employeeCount 可能是 Integer 或 Long
                Object countObj = item.get("employeeCount");
                if (countObj instanceof Integer) {
                    vo.setEmployeeCount((Integer) countObj);
                } else if (countObj instanceof Long) {
                    vo.setEmployeeCount(((Long) countObj).intValue());
                } else if (countObj instanceof BigDecimal) {
                    vo.setEmployeeCount(((BigDecimal) countObj).intValue());
                } else {
                    vo.setEmployeeCount(0);
                }

                rank.add(vo);
            }
        }

        // 按总积分降序排序
        rank.sort((a, b) -> Long.compare(b.getTotalPoints(), a.getTotalPoints()));

        return rank;
    }

    /**
     * 获取员工积分排名
     */
    @Override
    public List<EmployeeRankVO> getEmployeeRank(String timeRange, Integer limit) {
        List<EmployeeRankVO> rank = new ArrayList<>();

        // 获取当前时间作为结束时间
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = getStartTimeByRange(timeRange);

        // 确保开始时间是当天 00:00:00，结束时间是当天 23:59:59
        startTime = startTime.with(LocalTime.MIN);
        endTime = endTime.with(LocalTime.MAX);

        // 获取员工排名（在职员工，按积分余额排序）
        Integer typeIncome = PointsConstant.TYPE_INCOME;
        List<Map<String, Object>> empList = employeeMapper.getEmployeeRank(limit, startTime, endTime, typeIncome);

        if (empList != null) {
            for (Map<String, Object> item : empList) {
                EmployeeRankVO vo = new EmployeeRankVO();
                vo.setRealName((String) item.get("realName"));
                vo.setDepartment((String) item.get("department"));
                vo.setPointsBalance(safeToLong(item.get("pointsBalance")));
                vo.setTotalEarned(safeToLong(item.get("totalEarned")));
                rank.add(vo);
            }
        }

        return rank;
    }

    /**
     * 获取商品兑换统计
     */
    @Override
    public List<ProductStatsVO> getProductStats(String timeRange) {
        List<ProductStatsVO> stats = new ArrayList<>();

        // 获取当前时间作为结束时间
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = getStartTimeByRange(timeRange);

        // 确保开始时间是当天 00:00:00，结束时间是当天 23:59:59
        startTime = startTime.with(LocalTime.MIN);
        endTime = endTime.with(LocalTime.MAX);

        // 获取商品兑换统计
        List<Map<String, Object>> productList = exchangeOrderMapper.getProductStats(startTime, endTime);

        if (productList != null) {
            for (Map<String, Object> item : productList) {
                ProductStatsVO vo = new ProductStatsVO();
                vo.setProductName((String) item.get("productName"));
                vo.setCategory((String) item.get("category"));

                // exchangeCount 类型转换
                Object countObj = item.get("exchangeCount");
                if (countObj instanceof Long) {
                    vo.setExchangeCount(((Long) countObj).intValue());
                } else if (countObj instanceof Integer) {
                    vo.setExchangeCount((Integer) countObj);
                } else if (countObj instanceof BigDecimal) {
                    vo.setExchangeCount(((BigDecimal) countObj).intValue());
                } else {
                    vo.setExchangeCount(0);
                }

                vo.setTotalPoints(safeToLong(item.get("totalPoints")));

                // remainingStock 类型转换
                Object stockObj = item.get("remainingStock");
                if (stockObj instanceof Integer) {
                    vo.setRemainingStock((Integer) stockObj);
                } else if (stockObj instanceof Long) {
                    vo.setRemainingStock(((Long) stockObj).intValue());
                } else if (stockObj instanceof BigDecimal) {
                    vo.setRemainingStock(((BigDecimal) stockObj).intValue());
                } else {
                    vo.setRemainingStock(0);
                }

                stats.add(vo);
            }
        }

        // 按兑换次数降序排序
        stats.sort((a, b) -> Integer.compare(b.getExchangeCount(), a.getExchangeCount()));

        return stats;
    }

    /**
     * 个人积分趋势
     * @param employeeId
     * @param range
     * @return
     */
    /**
     * 个人积分趋势
     */
    @Override
    public Map<String, Object> getUserPointsTrend(Long employeeId, String range) {
        Map<String, Object> trend = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Long> incomeData = new ArrayList<>();
        List<Long> expenseData = new ArrayList<>();

        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime;
        int points;
        DateTimeFormatter formatter;

        switch (range) {
            case "week":
                points = 7;
                startTime = endTime.minusDays(6);
                formatter = DateTimeFormatter.ofPattern("MM/dd");
                break;
            case "month":
                points = 30;
                startTime = endTime.minusDays(29);
                formatter = DateTimeFormatter.ofPattern("MM/dd");
                break;
            case "year":
                points = 12;
                startTime = endTime.minusMonths(11);
                formatter = DateTimeFormatter.ofPattern("yyyy-MM");
                break;
            default:
                points = 30;
                startTime = endTime.minusDays(29);
                formatter = DateTimeFormatter.ofPattern("MM/dd");
        }

        startTime = startTime.with(LocalTime.MIN);

        for (int i = 0; i < points; i++) {
            LocalDateTime periodStart;
            LocalDateTime periodEnd;

            if (range.equals("year")) {
                // 按月统计：当前月的第一天 00:00:00 到最后一天 23:59:59
                LocalDateTime currentMonth = startTime.plusMonths(i);
                periodStart = currentMonth.withDayOfMonth(1).with(LocalTime.MIN);
                periodEnd = currentMonth.withDayOfMonth(currentMonth.toLocalDate().lengthOfMonth())
                        .with(LocalTime.MAX);
                dates.add(currentMonth.format(formatter));
            } else {
                // 按天统计
                LocalDateTime currentDay = startTime.plusDays(i);
                periodStart = currentDay.with(LocalTime.MIN);
                periodEnd = currentDay.with(LocalTime.MAX);
                dates.add(currentDay.format(formatter));
            }

            // 查询个人收入积分
            Long income = pointsRecordMapper.getUserPointsByPeriod(employeeId, periodStart, periodEnd, PointsConstant.TYPE_INCOME);
            incomeData.add(safeValue(income));

            // 查询个人支出积分
            Long expense = pointsRecordMapper.getUserPointsByPeriod(employeeId, periodStart, periodEnd, PointsConstant.TYPE_EXPENSE);
            expenseData.add(safeValue(expense));
        }

        trend.put("dates", dates);
        trend.put("incomeData", incomeData);
        trend.put("expenseData", expenseData);

        return trend;

    }

    /**
     * 个人部门排名
     * @param employeeId
     * @return
     */
    @Override
    public UserDepartmentRankVO getUserDepartmentRank(Long employeeId) {
        UserDepartmentRankVO result = new UserDepartmentRankVO();

        // 1. 获取员工信息
        Employee employee = employeeMapper.getById(employeeId);
        if (employee == null || employee.getDepartment() == null) {
            result.setDepartment(null);
            result.setTotalPoints(0L);
            result.setMyPoints(0L);
            result.setMyRank(0);
            result.setRankList(new ArrayList<>());
            return result;
        }

        String department = employee.getDepartment();
        Long myPoints = employee.getPointsBalance();

        // 2. 获取部门内所有员工
        List<Map<String, Object>> deptEmployees = employeeMapper.getEmployeesByDepartment(department);

        if (deptEmployees == null || deptEmployees.isEmpty()) {
            result.setDepartment(department);
            result.setTotalPoints(0L);
            result.setAveragePoints(0L);
            result.setEmployeeCount(0);
            result.setMyPoints(myPoints);
            result.setMyRank(0);
            result.setRankList(new ArrayList<>());
            return result;
        }

        // 3. 计算部门总积分和人均积分
        long totalPoints = 0;
        for (Map<String, Object> emp : deptEmployees) {
            totalPoints += ((Number) emp.get("points_balance")).longValue();
        }
        long averagePoints = totalPoints / deptEmployees.size();

        // 4. 构建排名列表
        List<DepartmentEmployeeRankVO> rankList = new ArrayList<>();
        int myRank = 0;

        for (int i = 0; i < deptEmployees.size(); i++) {
            Map<String, Object> emp = deptEmployees.get(i);
            Long empId = ((Number) emp.get("id")).longValue();
            DepartmentEmployeeRankVO rankVO = new DepartmentEmployeeRankVO();
            rankVO.setRealName((String) emp.get("real_name"));
            rankVO.setPointsBalance(((Number) emp.get("points_balance")).longValue());
            rankVO.setRank(i + 1);
            rankVO.setIsMe(empId.equals(employeeId));

            if (empId.equals(employeeId)) {
                myRank = i + 1;
            }

            rankList.add(rankVO);
        }

        // 5. 设置返回数据
        result.setDepartment(department);
        result.setTotalPoints(totalPoints);
        result.setAveragePoints(averagePoints);
        result.setEmployeeCount(deptEmployees.size());
        result.setMyPoints(myPoints);
        result.setMyRank(myRank);
        result.setRankList(rankList);

        return result;
    }

    /**
     * 计算趋势百分比
     * @param current 当前期数值
     * @param previous 上一期数值
     * @return 环比增长率（%）
     */
    private double calculateTrend(Long current, Long previous) {
        long curr = current != null ? current : 0L;
        long prev = previous != null ? previous : 0L;

        if (prev == 0) {
            return curr > 0 ? 100.0 : 0;
        }
        return ((double) (curr - prev) / prev) * 100;
    }

    /**
     * 安全转换 Long 值，将 null 转换为 0
     * @param value 待转换的 Long 值
     * @return 非 null 的 long 值
     */
    private long safeValue(Long value) {
        return value != null ? value : 0L;
    }

    /**
     * 计算上一期的开始时间
     * @param startTime 本期开始时间
     * @param endTime 本期结束时间
     * @return 上一期开始时间
     */
    private LocalDateTime getPreviousStartTime(LocalDateTime startTime, LocalDateTime endTime) {
        // 计算时间差（天数）
        long days = java.time.temporal.ChronoUnit.DAYS.between(startTime, endTime);
        // 上一期开始时间 = 本期开始时间往前推相同天数
        return startTime.minusDays(days);
    }

    /**
     * 根据时间范围类型获取开始时间
     * @param timeRange 时间范围类型（week、month、quarter、year）
     * @return 开始时间
     */
    private LocalDateTime getStartTimeByRange(String timeRange) {
        LocalDateTime now = LocalDateTime.now();
        if (timeRange == null || timeRange.trim().isEmpty()) {
            return now.minusMonths(1); // 默认返回一个月前
        }

        switch (timeRange) {
            case "week":
                return now.minusWeeks(1);
            case "month":
                return now.minusMonths(1);
            case "quarter":
                return now.minusMonths(3);
            case "year":
                return now.minusYears(1);
            default:
                return now.minusMonths(1);
        }
    }
}