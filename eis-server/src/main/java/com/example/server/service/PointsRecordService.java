package com.example.server.service;

import com.example.common.result.PageResult;
import com.example.pojo.dto.PointsGrantDTO;
import com.example.pojo.dto.PointsRecordQueryDTO;
import com.example.pojo.vo.PointsStatisticsVO;
import com.example.pojo.vo.UserPointStatisticsVO;
import com.example.pojo.vo.UserPointsStatisticsVO;
import com.example.pojo.vo.UserPointsVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;


public interface PointsRecordService {
    /**
     * 积分分页查询
     * @param queryDTO
     * @return
     */
    PageResult pageQuery(PointsRecordQueryDTO queryDTO);

    /**
     * 获取积分统计
     * @return
     */
    PointsStatisticsVO getStatistics();

    /**
     * 手动发放积分
     * @param grantDTO
     */
    void grantPoints(PointsGrantDTO grantDTO);


    /**
     * 获取当前用户累计获得累计消费积分
     * @return
     */
    UserPointStatisticsVO getUserStatistics();

    /**
     * 获取积分来源分布
     */
    List<Map<String, Object>> getSourceDistribution(Long currentId);

    /**
     *根据条件查询统计信息
     * @param queryDTO
     * @return
     */
    UserPointsStatisticsVO getStatisticsByCondition(PointsRecordQueryDTO queryDTO);




}
