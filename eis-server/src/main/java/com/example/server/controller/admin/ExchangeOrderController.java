package com.example.server.controller.admin;

import com.example.common.result.PageResult;
import com.example.common.result.Result;
import com.example.pojo.dto.OrderQueryDTO;
import com.example.pojo.entity.ExchangeOrder;
import com.example.pojo.vo.ExchangeOrderVO;
import com.example.server.service.ExchangeOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/order")
@Api(tags = "管理端订单")
@Slf4j
public class ExchangeOrderController {
    @Autowired
    private ExchangeOrderService exchangeOrderService;

    /**
     * 分页查询
     */
    @GetMapping("/list")
    @ApiOperation("分页查询")
    public Result<PageResult> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) Integer status,
                                   @RequestParam(required = false) String startTime,
                                   @RequestParam(required = false) String endTime){
        OrderQueryDTO orderQueryDTO = new OrderQueryDTO();
        orderQueryDTO.setPage(page);
        orderQueryDTO.setPageSize(pageSize);
        orderQueryDTO.setKeyword(keyword);
        orderQueryDTO.setStatus(status);
        orderQueryDTO.setStartTime(startTime);
        orderQueryDTO.setEndTime(endTime);
        PageResult pageResult = exchangeOrderService.list(orderQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 详情订单
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation("详情订单")
    public Result<ExchangeOrderVO> detail(@PathVariable Long id){
        ExchangeOrderVO exchangeOrderVO=exchangeOrderService.detail(id);
        return Result.success(exchangeOrderVO);
    }

    /**
     * 发货
     * @param id
     * @return
     */
    @PutMapping("/deliver/{id}")
    @ApiOperation("发货")
    public Result status(@PathVariable Long id){
        exchangeOrderService.deliver(id);
        return Result.success();
    }

    /**
     * 取消订单
     * @param id
     * @return
     */
    @PutMapping("/cancel/{id}")
    @ApiOperation("取消订单")
    public Result cancel(@PathVariable Long id){
        exchangeOrderService.cancel(id);
        return Result.success();
    }
}
