package com.example.server.mapper;

import com.example.pojo.dto.OrderQueryDTO;
import com.example.pojo.entity.ExchangeOrder;
import com.example.pojo.vo.ExchangeOrderVO;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface ExchangeOrderMapper {

    /**
     * 分页查询
     * @param orderQueryDTO
     * @return
     */
    Page<ExchangeOrder> list(OrderQueryDTO orderQueryDTO);

    /**
     * 详情订单
     * @param id
     * @return
     */
    ExchangeOrderVO detail(Long id);

    /**
     * 发货
     * @param id
     * @param status
     */
    @Update("update exchange_order set status=#{status} where id=#{id}")
    void status(Long id, Integer status);

    /**
     * 总订单数
     * @param startTime
     * @param endTime
     * @return
     */
    @Select("SELECT COUNT(id)" +
            "FROM exchange_order\n" +
            "WHERE create_time BETWEEN #{startTime} AND #{endTime}")
    Long getTotlOrders(LocalDateTime startTime, LocalDateTime endTime);

    @Select("SELECT SUM(quantity)" +
            "FROM exchange_order\n" +
            "WHERE create_time BETWEEN #{startTime} AND #{endTime}")
    Long getExchangedProducts(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取商品兑换统计
     */
    List<Map<String, Object>> getProductStats(@Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime);

    /**
     /**
     * 插入订单（包含 update_time）
     */
    @Insert("INSERT INTO exchange_order(" +
            "order_no, employee_id, product_id, product_name, product_image, " +
            "points_cost, quantity, total_points, status, " +
            "receiver_name, receiver_phone, receiver_address, remark, " +
            "exchange_time, create_time, update_time) " +
            "VALUES(" +
            "#{orderNo}, #{employeeId}, #{productId}, #{productName}, #{productImage}, " +
            "#{pointsCost}, #{quantity}, #{totalPoints}, #{status}, " +
            "#{receiverName}, #{receiverPhone}, #{receiverAddress}, #{remark}, " +
            "#{exchangeTime}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(ExchangeOrder order);

    @Select("SELECT * FROM exchange_order WHERE id = #{id}")
    ExchangeOrder getById(@Param("id") Long id);


    // 用户端：分页查询我的订单
    Page<ExchangeOrder> getMyOrders(@Param("employeeId") Long employeeId,
                                    @Param("queryDTO") OrderQueryDTO orderQueryDTO);

    @Update("UPDATE exchange_order SET status = #{status}, delivery_time = #{deliveryTime} WHERE id = #{id}")
    void deliver(@Param("id") Long id, @Param("status") Integer status, @Param("deliveryTime") LocalDateTime deliveryTime);

    @Update("UPDATE exchange_order SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE exchange_order SET status = #{status}, complete_time = #{completeTime} WHERE id = #{id}")
    void confirmOrder(@Param("id") Long id, @Param("completeTime") LocalDateTime completeTime,Integer status);
}
