package com.example.server.mapper;

import com.example.pojo.dto.WelfareProductDTO;
import com.example.pojo.dto.WelfareProductPageDTO;
import com.example.pojo.entity.WelfareProduct;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WelfareProductMapper {

    /**
     * 分页查询
     * @param welfareProductPageDTO
     * @return
     */
    Page<WelfareProduct> list(WelfareProductPageDTO welfareProductPageDTO);

    /**
     * 修改商品
     * @param welfareProductDTO
     */
    void update(WelfareProductDTO welfareProductDTO);

    /**
     * 根据id查询
     * @param id
     * @return
     */
    @Select("select * from welfare_product where id=#{id}")
    WelfareProduct getByid(Long id);


    void add(WelfareProductDTO welfareProductDTO);

    /**
     * 乐观锁扣减库存
     * @param id 商品ID
     * @param quantity 扣减数量
     * @param version 版本号
     * @return 影响行数（0表示失败）
     */
    int decreaseStockWithVersion(@Param("id") Long id,
                                 @Param("quantity") Integer quantity,
                                 @Param("version") Integer version);
}
