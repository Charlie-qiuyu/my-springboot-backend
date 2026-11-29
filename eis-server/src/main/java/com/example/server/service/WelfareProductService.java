package com.example.server.service;

import com.example.common.result.PageResult;
import com.example.pojo.dto.WelfareProductDTO;
import com.example.pojo.dto.WelfareProductPageDTO;
import com.example.pojo.entity.WelfareProduct;

import java.util.List;

public interface WelfareProductService {

    /**
     * 分页查询
     * @param welfareProductPageDTO
     * @return
     */
    PageResult list(WelfareProductPageDTO welfareProductPageDTO);

    /**
     * 修改商品状态
     * @param id
     */
    void status(Long id);

    /**
     * 修改商品
     * @param welfareProductDTO
     */
    void update(WelfareProductDTO welfareProductDTO);

    /**
     * 新增商品
     * @param welfareProductDTO
     */
    void add(WelfareProductDTO welfareProductDTO);

    /**
     * 删除商品
     * @param id
     * @return
     */
    void delete(Long id);

    /**
     * 用户端获取商品列表（只显示上架商品）
     */
    PageResult getUserProductList(Integer page, Integer pageSize, String keyword, String category);

    /**
     * 根据ID获取商品
     */
    WelfareProduct getById(Long id);

    /**
     * 获取所有商品分类
     */
    List<String> getCategories();

}
