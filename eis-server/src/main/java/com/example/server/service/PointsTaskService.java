package com.example.server.service;

import com.example.common.result.PageResult;
import com.example.pojo.dto.PointsTaskDTO;
import com.example.pojo.dto.PointsTaskPageDTO;

public interface PointsTaskService {
    /**
     * 分页查询
     * @param pointsTaskPageDTO
     */
    PageResult list(PointsTaskPageDTO pointsTaskPageDTO);

    /**
     * 修改积分任务
     * @param pointsTaskDTO
     */
    void update(PointsTaskDTO pointsTaskDTO);

    /**
     * 新增任务
     * @param pointsTaskDTO
     */
    void add(PointsTaskDTO pointsTaskDTO);

    /**
     * 删除任务
     * @param id
     */
    void delete(Long id);

    /**
     * 修改任务状态
     * @param id
     */
    void status(Long id);
}
