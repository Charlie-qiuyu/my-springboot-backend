package com.example.server.mapper;

import com.example.pojo.dto.PointsTaskDTO;
import com.example.pojo.dto.PointsTaskPageDTO;
import com.example.pojo.entity.PointsTask;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PointsTaskMapper {

    /**
     * 分页查询
     * @param pointsTaskPageDTO
     * @return
     */
    Page<PointsTask> list(PointsTaskPageDTO pointsTaskPageDTO);

    /**
     * 任务编辑
     * @param pointsTaskDTO
     */
    void update(PointsTaskDTO pointsTaskDTO);

    /**
     * 新增任务
     * @param pointsTaskDTO
     */
    @Insert("INSERT INTO points_task(" +
            "task_name, task_description, task_type, points_value, status, apply_department, " +
            "create_time,create_user,update_time,is_deleted)" +
            " VALUES (" +
            "#{taskName}, #{taskDescription}, #{taskType}, #{pointsValue}, #{status}, #{applyDepartment}, " +
            "#{createTime},#{createUser},#{updateTime},0)") // is_deleted 直接写死0
    void add(PointsTaskDTO pointsTaskDTO);

    /**
     * 根据id查信息
     * @param id
     * @return
     */
    @Select("select * from points_task where id=#{id}")
    PointsTask getByid(Long id);
}
