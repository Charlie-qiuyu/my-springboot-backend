package com.example.server.mapper;

import com.example.pojo.dto.PointsRecordQueryDTO;
import com.example.pojo.entity.PointsRecord;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface PointsRecordMapper{

    /**
     * 积分分页查询
     * @param queryDTO
     * @return
     */
    Page<PointsRecord> pageQuery(PointsRecordQueryDTO queryDTO);

    /**
     * 获取总发放积分
     */
    @Select("SELECT IFNULL(SUM(points), 0) FROM points_record WHERE type = 1")
    Long getTotalGranted();

    /**
     * 获取总消耗积分
     */
    @Select("SELECT IFNULL(SUM(points), 0) FROM points_record WHERE type = 2")
    Long getTotalConsumed();

    /**
     * 获取当前总积分（所有员工积分余额之和）
     */
    @Select("SELECT IFNULL(SUM(points_balance), 0) FROM employee WHERE is_deleted = 0")
    Long getTotalBalance();

    /**
     * 插入积分流水记录
     * @param record 积分流水记录
     * @return 影响行数
     */
    @Insert("INSERT INTO points_record (employee_id, type, points, balance_before, balance_after, " +
            "source_type, source_id, description, operator_id, create_time) " +
            "VALUES (#{employeeId}, #{type}, #{points}, #{balanceBefore}, #{balanceAfter}, " +
            "#{sourceType}, #{sourceId}, #{description}, #{operatorId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(PointsRecord record);

    /**
     * 活跃员工数
     * @param startTime
     * @param endTime
     * @return
     */
    @Select("SELECT COUNT(DISTINCT employee_id) AS employee_count\n" +
            "FROM points_record\n" +
            "WHERE create_time BETWEEN #{startTime} AND #{endTime}")
    long selectActive(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 总积分发放
     * @param startTime
     * @param endTime
     * @return
     */
    @Select("SELECT SUM(points)  " +
            "FROM points_record\n" +
            "WHERE create_time BETWEEN #{startTime} AND #{endTime} AND type=#{typeIncome}" )
    Long getTotalPoints(LocalDateTime startTime, LocalDateTime endTime, Integer typeIncome);



    /**
     * 获取积分来源分布
     */
    List<Map<String, Object>> getPointsSourceDistribution(@Param("startTime") LocalDateTime startTime,
                                                          @Param("endTime") LocalDateTime endTime,
                                                          @Param("type") Integer type);

    /**
     * 获取用户指定时间范围内的积分
     * @param employeeId 员工ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param type 积分类型（1-收入，2-支出）
     * @return 积分总和
     */
    @Select("SELECT IFNULL(SUM(points), 0) FROM points_record " +
            "WHERE employee_id = #{employeeId} " +
            "AND create_time BETWEEN #{startTime} AND #{endTime} " +
            "AND type = #{type}")
    Long getUserPointsByPeriod(@Param("employeeId") Long employeeId,
                               @Param("startTime") LocalDateTime startTime,
                               @Param("endTime") LocalDateTime endTime,
                               @Param("type") Integer type);

    @Select("SELECT SUM(points) FROM points_record WHERE type=#{type} AND employee_id=#{currentId}")
    Long getUserPointsByType(Long currentId, Integer type);

    /**
     * 获取用户积分来源分布
     */
    @Select("SELECT source_type AS sourceType, SUM(points) AS totalPoints " +
            "FROM points_record WHERE employee_id = #{employeeId} AND type = #{type} " +
            "GROUP BY source_type ORDER BY totalPoints DESC")
    List<Map<String, Object>> getUserSourceDistribution(@Param("employeeId") Long employeeId,@Param("type") Integer type);

    /**
     *根据条件查询积分总数
     * @param queryDTO
     * @param type
     * @return
     */
    Integer getTotalPointsByCondition(@Param("queryDTO") PointsRecordQueryDTO queryDTO, @Param("type") Integer type);

    @Select("SELECT points FROM points_record WHERE employee_id=#{currentId}")
    Long getUserPointsById(Long currentId);
}