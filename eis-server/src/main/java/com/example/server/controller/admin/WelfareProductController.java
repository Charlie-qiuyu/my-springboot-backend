package com.example.server.controller.admin;

import com.example.common.result.PageResult;
import com.example.common.result.Result;
import com.example.pojo.dto.WelfareProductDTO;
import com.example.pojo.dto.WelfareProductPageDTO;
import com.example.server.service.WelfareProductService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/product")
@Slf4j
@Api(tags = "商品管理")
public class WelfareProductController {
    @Autowired
    private WelfareProductService welfareProductService;

    /**
     * 分页查询
     * @param page
     * @param pageSize
     * @param productName
     * @param category
     * @param status
     * @return
     */

    @GetMapping("/list")
    @ApiOperation("分页查询")
    public Result<PageResult> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) String  productName,
                                   @RequestParam(required = false) String category,
                                   @RequestParam(required = false) Integer status){
        WelfareProductPageDTO welfareProductPageDTO=WelfareProductPageDTO.builder()
                .page(page)
                .pageSize(pageSize)
                .ProductName(productName)
                .category(category)
                .status(status)
                .build();

        PageResult pageResult=welfareProductService.list(welfareProductPageDTO);
        return Result.success(pageResult);
    }

    /**
     * 修改商品
     * @param welfareProductDTO
     * @return
     */
    @PutMapping
    @ApiOperation("修改商品")
    public Result update(@RequestBody WelfareProductDTO welfareProductDTO){
        welfareProductService.update(welfareProductDTO);
        return Result.success();
    }

    /**
     * 修改商品状态
     * @param id
     * @return
     */
    @PutMapping("/status/{id}")
    @ApiOperation("修改商品状态")
    public Result status(@PathVariable Long id){
        welfareProductService.status(id);
        return Result.success();
    }

    /**
     * 新增商品
     * @param welfareProductDTO
     * @return
     */
    @PostMapping
    @ApiOperation("新增商品")
    public Result add(@RequestBody WelfareProductDTO welfareProductDTO){
        welfareProductService.add(welfareProductDTO);
        return Result.success();
    }


    /**
     * 删除商品
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除商品")
    public Result delete(@PathVariable Long id){
        welfareProductService.delete(id);
        return Result.success();
    }

}
