package com.example.server.controller.user;

import com.example.common.context.BaseContext;
import com.example.common.result.PageResult;
import com.example.common.result.Result;
import com.example.pojo.dto.OrderQueryDTO;
import com.example.pojo.vo.ExchangeOrderVO;
import com.example.server.service.ExchangeOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/order")
@Api(tags = "用户端订单接口")
@Slf4j
public class UserOrderController {

    @Autowired
    private ExchangeOrderService exchangeOrderService;

    /**
     * 获取我的订单列表
     */
    @GetMapping("/list")
    @ApiOperation("获取我的订单列表")
    public Result<PageResult> getMyOrders(OrderQueryDTO orderQueryDTO) {
        log.info("用户端获取我的订单列表: {}", orderQueryDTO);
        Long employeeId = BaseContext.getCurrentId();
        PageResult pageResult = exchangeOrderService.getMyOrders(employeeId, orderQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    @ApiOperation("获取订单详情")
    public Result<ExchangeOrderVO> getOrderDetail(@PathVariable Long id) {
        log.info("用户端获取订单详情: id={}", id);
        Long employeeId = BaseContext.getCurrentId();
        ExchangeOrderVO vo = exchangeOrderService.getOrderDetail(employeeId, id);
        return Result.success(vo);
    }

    /**
     * 取消订单
     */
    @PutMapping("/cancel/{id}")
    @ApiOperation("取消订单")
    public Result cancelOrder(@PathVariable Long id) {
        log.info("用户端取消订单: id={}", id);
        Long employeeId = BaseContext.getCurrentId();
        exchangeOrderService.userCancel(employeeId, id);
        return Result.success();
    }

    /**
     * 确认收货
     */
    @PutMapping("/confirm/{id}")
    @ApiOperation("确认收货")
    public Result confirmOrder(@PathVariable Long id) {
        log.info("用户端确认收货: id={}", id);
        Long employeeId = BaseContext.getCurrentId();
        exchangeOrderService.confirmOrder(employeeId, id);
        return Result.success();
    }
}