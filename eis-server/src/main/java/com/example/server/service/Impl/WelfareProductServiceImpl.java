package com.example.server.service.Impl;

import com.example.common.constant.DeleteConstant;
import com.example.common.constant.StatusConstant;
import com.example.common.context.BaseContext;
import com.example.common.result.PageResult;
import com.example.pojo.dto.WelfareProductDTO;

import com.example.pojo.dto.WelfareProductPageDTO;
import com.example.pojo.entity.WelfareProduct;
import com.example.server.mapper.WelfareProductMapper;
import com.example.server.service.WelfareProductService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class WelfareProductServiceImpl implements WelfareProductService {

    @Autowired
    private WelfareProductMapper welfareProductMapper;

    /**
     * 分页查询
     * @param welfareProductPageDTO
     * @return
     */
    @Override
    public PageResult list(WelfareProductPageDTO welfareProductPageDTO) {
        Integer page = welfareProductPageDTO.getPage();
        Integer pageSize = welfareProductPageDTO.getPageSize();
        PageHelper.startPage(page,pageSize);
        Page<WelfareProduct> welfareProductPage=welfareProductMapper.list(welfareProductPageDTO);
        List<WelfareProduct> result = welfareProductPage.getResult();
        long total = welfareProductPage.getTotal();
        return new PageResult(total,result);
    }

    /**
     * 修改商品状态
     * @param id
     */
    @Override
    public void status(Long id) {
        Long currentId = BaseContext.getCurrentId();
        WelfareProduct welfareProduct=welfareProductMapper.getByid(id);
        WelfareProductDTO welfareProductDTO=new WelfareProductDTO();
        BeanUtils.copyProperties(welfareProduct,welfareProductDTO);

        if(welfareProductDTO.getStatus()== StatusConstant.PUTON){
            welfareProductDTO.setStatus(StatusConstant.PUTOFF);
        }
        else {
            welfareProductDTO.setStatus(StatusConstant.PUTON);
        }

        welfareProductDTO.setUpdateUser(currentId);
        welfareProductDTO.setUpdateTime(LocalDateTime.now());
        welfareProductMapper.update(welfareProductDTO);

    }

    @Override
    public void update(WelfareProductDTO welfareProductDTO) {
        Long currentId = BaseContext.getCurrentId();
        welfareProductDTO.setUpdateTime(LocalDateTime.now());
        welfareProductDTO.setUpdateUser(currentId);
        welfareProductMapper.update(welfareProductDTO);
    }

    /**
     * 新增商品
     * @param welfareProductDTO
     */
    @Override
    public void add(WelfareProductDTO welfareProductDTO) {
        Long currentId = BaseContext.getCurrentId();
        welfareProductDTO.setCreateUser(currentId);
        welfareProductDTO.setCreateTime(LocalDateTime.now());
        welfareProductDTO.setUpdateTime(LocalDateTime.now());
        welfareProductDTO.setStatus(StatusConstant.PUTON);
        welfareProductDTO.setIsDeleted(DeleteConstant.IS_DELETE_N);
        welfareProductMapper.add(welfareProductDTO);
    }

    /**
     * 删除商品
     * @param id
     * @return
     */
    @Override
    public void delete(Long id) {
        Long currentId = BaseContext.getCurrentId();
        WelfareProduct welfareProduct=welfareProductMapper.getByid(id);
        WelfareProductDTO welfareProductDTO=new WelfareProductDTO();
        BeanUtils.copyProperties(welfareProduct,welfareProductDTO);
        welfareProductDTO.setUpdateTime(LocalDateTime.now());
        welfareProductDTO.setUpdateUser(currentId);
        welfareProductDTO.setIsDeleted(DeleteConstant.IS_DELETE_Y);
        welfareProductMapper.update(welfareProductDTO);
    }

    @Override
    public PageResult getUserProductList(Integer page, Integer pageSize, String keyword, String category) {
        PageHelper.startPage(page, pageSize);

        // 只查询上架的商品
        WelfareProductPageDTO pageDTO = new WelfareProductPageDTO();
        pageDTO.setPage(page);
        pageDTO.setPageSize(pageSize);
        pageDTO.setProductName(keyword);
        pageDTO.setCategory(category);
        pageDTO.setStatus(StatusConstant.PUTON);  // 只显示上架商品

        Page<WelfareProduct> productPage = welfareProductMapper.list(pageDTO);
        return new PageResult(productPage.getTotal(), productPage.getResult());
    }

    @Override
    public WelfareProduct getById(Long id) {
        return welfareProductMapper.getByid(id);
    }

    @Override
    public List<String> getCategories() {
        return Arrays.asList("实物", "虚拟", "假期", "其他");
    }
}
