package com.example.server.controller.user;

import com.example.common.context.BaseContext;
import com.example.common.result.PageResult;
import com.example.common.result.Result;
import com.example.pojo.dto.ExchangeDTO;
import com.example.pojo.entity.WelfareProduct;
import com.example.pojo.vo.WelfareProductVO;
import com.example.server.service.WelfareProductService;
import com.example.server.service.ExchangeOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/mall")
@Api(tags = "用户端福利商城")
@Slf4j
public class UserMallController {

    @Autowired
    private WelfareProductService welfareProductService;

    @Autowired
    private ExchangeOrderService exchangeOrderService;

    /**
     * 获取商品列表
     */
    @GetMapping("/list")
    @ApiOperation("获取商品列表")
    public Result<PageResult> getProductList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        log.info("用户端获取商品列表: page={}, pageSize={}, keyword={}, category={}", page, pageSize, keyword, category);
        PageResult result = welfareProductService.getUserProductList(page, pageSize, keyword, category);
        return Result.success(result);
    }

    /**
     * 获取商品详情
     */
    @GetMapping("/{id}")
    @ApiOperation("获取商品详情")
    public Result<WelfareProduct> getProductDetail(@PathVariable Long id) {
        log.info("用户端获取商品详情: id={}", id);
        WelfareProduct product = welfareProductService.getById(id);
        return Result.success(product);
    }

    /**
     * 兑换商品
     */
    @PostMapping("/exchange")
    @ApiOperation("兑换商品")
    public Result exchangeProduct(@RequestBody ExchangeDTO exchangeDTO) {
        log.info("用户端兑换商品: {}", exchangeDTO);
        Long employeeId = BaseContext.getCurrentId();
        exchangeOrderService.exchange(employeeId, exchangeDTO);
        return Result.success();
    }

    /**
     * 获取商品分类
     */
    @GetMapping("/categories")
    @ApiOperation("获取商品分类")
    public Result<List<String>> getCategories() {
        log.info("用户端获取商品分类");
        List<String> categories = welfareProductService.getCategories();
        return Result.success(categories);
    }
}