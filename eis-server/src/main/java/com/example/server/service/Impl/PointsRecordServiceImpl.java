package com.example.server.service.Impl;

import com.example.common.constant.PointsConstant;
import com.example.common.context.BaseContext;
import com.example.common.result.PageResult;
import com.example.pojo.dto.EmployeeDTO;
import com.example.pojo.dto.PointsGrantDTO;
import com.example.pojo.dto.PointsRecordQueryDTO;
import com.example.pojo.entity.Employee;
import com.example.pojo.entity.PointsRecord;
import com.example.pojo.vo.PointsStatisticsVO;
import com.example.pojo.vo.UserPointStatisticsVO;
import com.example.pojo.vo.UserPointsStatisticsVO;
import com.example.pojo.vo.UserPointsVO;
import com.example.server.mapper.EmployeeMapper;
import com.example.server.mapper.PointsRecordMapper;
import com.example.server.service.PointsRecordService;
import com.github.pagehelper.Constant;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class PointsRecordServiceImpl implements PointsRecordService {

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    @Override
    public PageResult pageQuery(PointsRecordQueryDTO queryDTO) {

        Integer page = queryDTO.getPage();
        Integer pageSize = queryDTO.getPageSize();

        PageHelper.startPage(page,pageSize);
        Page<PointsRecord> pointsRecordPage=pointsRecordMapper.pageQuery(queryDTO);
        long total = pointsRecordPage.getTotal();
        List<PointsRecord> result = pointsRecordPage.getResult();
        return new PageResult(total,result);
    }

    /**
     * 获取积分统计
     * @return
     */
    @Override
    public PointsStatisticsVO getStatistics() {
        PointsStatisticsVO statistics = new PointsStatisticsVO();
        statistics.setTotalGranted(pointsRecordMapper.getTotalGranted());
        statistics.setTotalConsumed(pointsRecordMapper.getTotalConsumed());
        statistics.setTotalBalance(pointsRecordMapper.getTotalBalance());
        return statistics;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantPoints(PointsGrantDTO grantDTO) {
        Long operatorId = BaseContext.getCurrentId();
        if (operatorId == null) {
            throw new RuntimeException("操作员未登录");
        }

        // 1. 查询员工信息
        Employee employee = employeeMapper.getById(grantDTO.getEmployeeId());
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }
        // 2. 记录变动前的余额
        Long balanceBefore = employee.getPointsBalance();
        Long balanceAfter = balanceBefore + grantDTO.getPoints();

        // 3. 更新员工积分余额
        employee.setPointsBalance(balanceAfter);
        employee.setUpdateTime(LocalDateTime.now());

        EmployeeDTO employeeDTO=new EmployeeDTO();
        BeanUtils.copyProperties(employee,employeeDTO);
        employeeMapper.update(employeeDTO);

        // 4. 记录积分流水
        PointsRecord record = new PointsRecord();
        record.setEmployeeId(employeeDTO.getId());
        record.setType(PointsConstant.TYPE_INCOME); // 1-收入
        record.setPoints(grantDTO.getPoints());
        record.setBalanceBefore(balanceBefore);
        record.setBalanceAfter(balanceAfter);
        record.setSourceType(grantDTO.getSourceType());
        record.setDescription(grantDTO.getDescription());
        record.setOperatorId(operatorId);
        record.setCreateTime(LocalDateTime.now());

        pointsRecordMapper.insert(record);
    }

    /**
     * 获取当前用户累计获得累计消费积分
     * @return
     */
    @Override
    public UserPointStatisticsVO getUserStatistics() {
        //用户id
        Long currentId = BaseContext.getCurrentId();
        //累计获得积分类型
        Integer typeIncome = PointsConstant.TYPE_INCOME;
        //累计消费积分类型
        Integer typeExpense = PointsConstant.TYPE_EXPENSE;

        Long Income=pointsRecordMapper.getUserPointsByType(currentId,typeIncome);
        Long Expense=pointsRecordMapper.getUserPointsByType(currentId,typeExpense);

        UserPointStatisticsVO userPointStatisticsVO= UserPointStatisticsVO.builder()
                .totalEarned(Income)
                .totalSpent(Expense)
                .build();
        return userPointStatisticsVO;
    }

    /**
     * 获取积分来源分布
     */
    @Override
    public List<Map<String, Object>> getSourceDistribution(Long employeeId) {
        Integer type = PointsConstant.TYPE_INCOME;
        return pointsRecordMapper.getUserSourceDistribution(employeeId,type);
    }


    /**
     * 根据条件查询统计信息（新增）
     */
    @Override
    public UserPointsStatisticsVO getStatisticsByCondition(PointsRecordQueryDTO queryDTO) {
        // 查询总收入
        Integer income = pointsRecordMapper.getTotalPointsByCondition(queryDTO, PointsConstant.TYPE_INCOME);
        // 查询总支出
        Integer expense = pointsRecordMapper.getTotalPointsByCondition(queryDTO, PointsConstant.TYPE_EXPENSE);

        income = income != null ? income : 0;
        expense = expense != null ? expense : 0;

        return UserPointsStatisticsVO.builder()
                .income(income)
                .expense(expense)
                .net(income - expense)
                .build();
    }




}
