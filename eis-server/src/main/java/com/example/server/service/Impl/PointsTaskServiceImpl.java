package com.example.server.service.Impl;

import com.example.common.constant.DeleteConstant;
import com.example.common.constant.StatusConstant;
import com.example.common.context.BaseContext;
import com.example.common.result.PageResult;
import com.example.pojo.dto.PointsTaskDTO;
import com.example.pojo.dto.PointsTaskPageDTO;
import com.example.pojo.entity.PointsTask;
import com.example.server.mapper.PointsTaskMapper;
import com.example.server.service.PointsTaskService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PointsTaskServiceImpl implements PointsTaskService {

    @Autowired
    private PointsTaskMapper pointsTaskMapper;

    /**
     * 分页查询
     * @param pointsTaskPageDTO
     */
    @Override
    public  PageResult list(PointsTaskPageDTO pointsTaskPageDTO) {
        Integer page = pointsTaskPageDTO.getPage();
        Integer pageSize = pointsTaskPageDTO.getPageSize();

        PageHelper.startPage(page,pageSize);

        Page<PointsTask> pointsTaskPage=pointsTaskMapper.list(pointsTaskPageDTO);
        long total = pointsTaskPage.getTotal();
        List<PointsTask> result = pointsTaskPage.getResult();

        return new PageResult(total,result);
    }

    /**
     * 修改积分任务
     * @param pointsTaskDTO
     */
    @Override
    public void update(PointsTaskDTO pointsTaskDTO) {
        Long id = BaseContext.getCurrentId();
        pointsTaskDTO.setUpdateTime(LocalDateTime.now());
        pointsTaskDTO.setUpdateUser(id);
        pointsTaskMapper.update(pointsTaskDTO);
    }

    /**
     * 新增任务
     * @param pointsTaskDTO
     */
    @Override
    public void add(PointsTaskDTO pointsTaskDTO) {
        Long id = BaseContext.getCurrentId();
        pointsTaskDTO.setCreateTime(LocalDateTime.now());
        pointsTaskDTO.setCreateUser(id);
        pointsTaskDTO.setStatus(StatusConstant.ENABLED);
        pointsTaskDTO.setUpdateTime(LocalDateTime.now());
        pointsTaskMapper.add(pointsTaskDTO);
    }

    /**
     * 删除任务
     * @param id
     */
    @Override
    public void delete(Long id) {
        Long currentId = BaseContext.getCurrentId();
        PointsTask pointsTask=pointsTaskMapper.getByid(id);
        PointsTaskDTO pointsTaskDTO=new PointsTaskDTO();
        BeanUtils.copyProperties(pointsTask,pointsTaskDTO);
        pointsTaskDTO.setUpdateTime(LocalDateTime.now());
        pointsTaskDTO.setUpdateUser(currentId);
        pointsTaskDTO.setIsDeleted(DeleteConstant.IS_DELETE_Y);
        pointsTaskMapper.update(pointsTaskDTO);
    }

    /**
     * 修改任务状态
     * @param id
     */
    @Override
    public void status(Long id) {
        Long currentId = BaseContext.getCurrentId();
        PointsTask pointsTask=pointsTaskMapper.getByid(id);
        PointsTaskDTO pointsTaskDTO=new PointsTaskDTO();
        BeanUtils.copyProperties(pointsTask,pointsTaskDTO);
        if (pointsTaskDTO.getStatus()==StatusConstant.DISABLED) {
            pointsTaskDTO.setStatus(StatusConstant.ENABLED);
        }else
        {
            pointsTaskDTO.setStatus(StatusConstant.DISABLED);
        }
        pointsTaskDTO.setUpdateUser(currentId);
        pointsTaskDTO.setUpdateTime(LocalDateTime.now());

        pointsTaskMapper.update(pointsTaskDTO);
    }
}
