package com.example.server.service;

import com.example.common.result.PageResult;
import com.example.pojo.dto.ExchangeDTO;
import com.example.pojo.dto.OrderQueryDTO;
import com.example.pojo.vo.ExchangeOrderVO;

public interface ExchangeOrderService {
    /**
     * 分页查询
     * @param orderQueryDTO
     * @return
     */
    PageResult list(OrderQueryDTO orderQueryDTO);

    /**
     * 详情订单
     * @param id
     * @return
     */
    ExchangeOrderVO detail(Long id);

    /**
     * 发货
     * @param id
     */
    void deliver(Long id);


    /**
     * 取消订单
     * @param id
     */
    void cancel(Long id);



    /**
     * 兑换商品
     */
    void exchange(Long employeeId, ExchangeDTO exchangeDTO);

    // 用户端
    PageResult getMyOrders(Long employeeId, OrderQueryDTO orderQueryDTO);
    ExchangeOrderVO getOrderDetail(Long employeeId, Long id);
    void userCancel(Long employeeId, Long id);
    void confirmOrder(Long employeeId, Long id);
}
