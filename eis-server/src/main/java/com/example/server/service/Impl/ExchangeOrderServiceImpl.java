package com.example.server.service.Impl;

import com.example.common.constant.PointsConstant;
import com.example.common.constant.StatusConstant;
import com.example.common.context.BaseContext;
import com.example.common.exception.BusinessException;
import com.example.common.exception.InsufficientPointsException;
import com.example.common.exception.StockInsufficientException;
import com.example.common.result.PageResult;
import com.example.pojo.dto.EmployeeDTO;
import com.example.pojo.dto.ExchangeDTO;
import com.example.pojo.dto.OrderQueryDTO;
import com.example.pojo.dto.WelfareProductDTO;
import com.example.pojo.entity.Employee;
import com.example.pojo.entity.ExchangeOrder;
import com.example.pojo.entity.PointsRecord;
import com.example.pojo.entity.WelfareProduct;
import com.example.pojo.vo.ExchangeOrderVO;
import com.example.server.mapper.EmployeeMapper;
import com.example.server.mapper.ExchangeOrderMapper;
import com.example.server.mapper.PointsRecordMapper;
import com.example.server.mapper.WelfareProductMapper;
import com.example.server.service.ExchangeOrderService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class ExchangeOrderServiceImpl implements ExchangeOrderService {

    @Autowired
    private ExchangeOrderMapper exchangeOrderMapper;

    @Autowired
    private WelfareProductMapper welfareProductMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "EX" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Override
    public PageResult list(OrderQueryDTO orderQueryDTO) {
        Integer page = orderQueryDTO.getPage();
        Integer pageSize = orderQueryDTO.getPageSize();
        PageHelper.startPage(page, pageSize);
        Page<ExchangeOrder> exchangeOrderPage = exchangeOrderMapper.list(orderQueryDTO);
        return new PageResult(exchangeOrderPage.getTotal(), exchangeOrderPage.getResult());
    }

    @Override
    public ExchangeOrderVO detail(Long id) {
        return exchangeOrderMapper.detail(id);
    }


    /**
     * 发货
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deliver(Long id) {
        // 1. 查询订单
        ExchangeOrder order = exchangeOrderMapper.getById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 2. 检查订单状态（只有待兑换的订单可以发货）
        if (order.getStatus() != StatusConstant.UNPAID) {
            throw new BusinessException("只有待兑换的订单可以发货");
        }

        // 3. 更新订单状态为已兑换，并记录发货时间
        exchangeOrderMapper.deliver(id, StatusConstant.PAID, LocalDateTime.now());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        // 1. 获取订单信息
        ExchangeOrder order = exchangeOrderMapper.getById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != StatusConstant.UNPAID) {
            throw new BusinessException("只有待兑换的订单可以取消");
        }

        // 2. 获取商品信息（恢复库存）
        WelfareProduct product = welfareProductMapper.getByid(order.getProductId());
        if (product != null) {
            product.setStock(product.getStock() + order.getQuantity());
            WelfareProductDTO productDTO = new WelfareProductDTO();
            BeanUtils.copyProperties(product, productDTO);
            welfareProductMapper.update(productDTO);
        }

        // 3. 获取员工信息（退还积分）
        Employee employee = employeeMapper.getById(order.getEmployeeId());
        if (employee != null) {
            Long beforeBalance = employee.getPointsBalance();
            Long afterBalance = beforeBalance + order.getTotalPoints();  // 退还积分

            employee.setPointsBalance(afterBalance);
            EmployeeDTO employeeDTO = new EmployeeDTO();
            BeanUtils.copyProperties(employee, employeeDTO);
            employeeMapper.update(employeeDTO);

            // 4. 记录积分流水（退还记录）
            PointsRecord record = new PointsRecord();
            record.setEmployeeId(order.getEmployeeId());
            record.setType(PointsConstant.TYPE_INCOME);  // 收入类型
            record.setPoints(order.getTotalPoints());
            record.setBalanceBefore(beforeBalance);
            record.setBalanceAfter(afterBalance);
            record.setSourceType("CANCEL_ORDER");
            record.setSourceId(order.getId());
            record.setDescription("取消订单：" + order.getOrderNo() + "，退还积分" + order.getTotalPoints());
            record.setOperatorId(BaseContext.getCurrentId());
            record.setCreateTime(LocalDateTime.now());
            pointsRecordMapper.insert(record);
        }

        // 5. 更新订单状态为已取消
        exchangeOrderMapper.status(id, StatusConstant.CANCELLED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void exchange(Long employeeId, ExchangeDTO exchangeDTO) {
        // 1. 获取商品信息
        WelfareProduct product = welfareProductMapper.getByid(exchangeDTO.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (product.getStatus() != StatusConstant.PUTON) {
            throw new BusinessException("商品已下架");
        }
        if (product.getStock() < exchangeDTO.getQuantity()) {
            throw new StockInsufficientException("库存不足");
        }

        // 2. 获取员工信息
        Employee employee = employeeMapper.getById(employeeId);
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }

        // 3. 计算所需积分
        Long totalPoints = product.getPointsPrice() * exchangeDTO.getQuantity();
        if (employee.getPointsBalance() < totalPoints) {
            throw new InsufficientPointsException("积分不足");
        }

        // 4. 乐观锁扣减库存
        int rows = welfareProductMapper.decreaseStockWithVersion(
                product.getId(),
                exchangeDTO.getQuantity(),
                product.getVersion()
        );
        if (rows == 0) {
            throw new BusinessException("库存不足或数据已被修改，请重试");
        }

        // 5. 扣减积分
        Long beforeBalance = employee.getPointsBalance();
        Long afterBalance = beforeBalance - totalPoints;

        employee.setPointsBalance(afterBalance);
        EmployeeDTO employeeDTO = new EmployeeDTO();
        BeanUtils.copyProperties(employee, employeeDTO);
        employeeMapper.update(employeeDTO);

        // 6. 记录积分流水
        PointsRecord record = new PointsRecord();
        record.setEmployeeId(employeeId);
        record.setType(PointsConstant.TYPE_EXPENSE);
        record.setPoints(totalPoints);
        record.setBalanceBefore(beforeBalance);
        record.setBalanceAfter(afterBalance);
        record.setSourceType(PointsConstant.SOURCE_EXCHANGE);
        record.setSourceId(product.getId());
        record.setDescription("兑换商品：" + product.getProductName() + " x" + exchangeDTO.getQuantity());
        record.setOperatorId(employeeId);
        record.setCreateTime(LocalDateTime.now());

        pointsRecordMapper.insert(record);

        // 7. 创建订单
        ExchangeOrder order = new ExchangeOrder();
        order.setOrderNo(generateOrderNo());
        order.setEmployeeId(employeeId);
        order.setProductId(product.getId());
        order.setProductName(product.getProductName());
        order.setProductImage(product.getProductImage());
        order.setPointsCost(product.getPointsPrice());
        order.setQuantity(exchangeDTO.getQuantity());
        order.setTotalPoints(totalPoints);
        order.setStatus(StatusConstant.UNPAID);  // 待兑换
        order.setReceiverName(exchangeDTO.getReceiverName());
        order.setReceiverPhone(exchangeDTO.getReceiverPhone());
        order.setReceiverAddress(exchangeDTO.getReceiverAddress());
        order.setRemark(exchangeDTO.getRemark());
        order.setExchangeTime(LocalDateTime.now());
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        exchangeOrderMapper.insert(order);
    }


    // ==================== 用户端 ====================

    @Override
    public PageResult getMyOrders(Long employeeId, OrderQueryDTO orderQueryDTO) {
        Integer page = orderQueryDTO.getPage();
        Integer pageSize = orderQueryDTO.getPageSize();
        PageHelper.startPage(page, pageSize);
        Page<ExchangeOrder> orderPage = exchangeOrderMapper.getMyOrders(employeeId, orderQueryDTO);
        return new PageResult(orderPage.getTotal(), orderPage.getResult());
    }

    @Override
    public ExchangeOrderVO getOrderDetail(Long employeeId, Long id) {
        ExchangeOrderVO vo = exchangeOrderMapper.detail(id);
        if (vo == null || !vo.getEmployeeId().equals(employeeId)) {
            throw new BusinessException("订单不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void userCancel(Long employeeId, Long id) {
        ExchangeOrder order = exchangeOrderMapper.getById(id);
        if (order == null || !order.getEmployeeId().equals(employeeId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != StatusConstant.UNPAID) {
            throw new BusinessException("只有待兑换的订单可以取消");
        }

        // 恢复库存
        WelfareProduct product = welfareProductMapper.getByid(order.getProductId());
        if (product != null) {
            product.setStock(product.getStock() + order.getQuantity());
            WelfareProductDTO productDTO = new WelfareProductDTO();
            BeanUtils.copyProperties(product, productDTO);
            welfareProductMapper.update(productDTO);
        }

        // 退还积分
        Employee employee = employeeMapper.getById(employeeId);
        if (employee != null) {
            Long beforeBalance = employee.getPointsBalance();
            Long afterBalance = beforeBalance + order.getTotalPoints();

            employee.setPointsBalance(afterBalance);
            EmployeeDTO employeeDTO = new EmployeeDTO();
            BeanUtils.copyProperties(employee, employeeDTO);
            employeeMapper.update(employeeDTO);

            PointsRecord record = new PointsRecord();
            record.setEmployeeId(employeeId);
            record.setType(PointsConstant.TYPE_INCOME);
            record.setPoints(order.getTotalPoints());
            record.setBalanceBefore(beforeBalance);
            record.setBalanceAfter(afterBalance);
            record.setSourceType("USER_CANCEL");
            record.setSourceId(order.getId());
            record.setDescription("用户取消订单：" + order.getOrderNo() + "，退还积分" + order.getTotalPoints());
            record.setOperatorId(employeeId);
            record.setCreateTime(LocalDateTime.now());
            pointsRecordMapper.insert(record);
        }

        exchangeOrderMapper.updateStatus(id, StatusConstant.CANCELLED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(Long employeeId, Long id) {
        ExchangeOrder order = exchangeOrderMapper.getById(id);
        if (order == null || !order.getEmployeeId().equals(employeeId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != StatusConstant.PAID) {
            throw new BusinessException("只有已兑换的订单可以确认收货");
        }
        Integer status = StatusConstant.completed;
        exchangeOrderMapper.confirmOrder(id, LocalDateTime.now(),status);
    }
}