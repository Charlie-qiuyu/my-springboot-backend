package com.example.server.mapper;

import com.example.pojo.dto.UserTaskQueryDTO;
import com.example.pojo.entity.UserTask;
import com.example.pojo.vo.TaskVO;
import com.example.pojo.vo.UserTaskVO;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserTaskMapper {

    // 获取可领取的任务列表 - 使用 XML
    Page<TaskVO> getAvailableTasks();

    // 获取我的任务列表 - 使用 XML
    Page<UserTaskVO> getMyTasks(@Param("employeeId") Long employeeId,
                                @Param("status") Integer status);

    /**
     * 检查用户是否已领取任务（返回所有记录）
     */
    @Select("SELECT * FROM user_task WHERE employee_id = #{employeeId} AND task_id = #{taskId}")
    List<UserTask> checkUserTask(@Param("employeeId") Long employeeId, @Param("taskId") Long taskId);

    // 获取用户任务详情 - 使用 XML（不要同时使用注解）
    UserTaskVO getUserTaskById(Long id);

    // 更新用户任务 - 使用 XML
    void update(UserTask userTask);

    // 获取待审核任务列表 - 使用 XML
    Page<UserTaskVO> getPendingTasks(@Param("keyword") String keyword);

    // 插入用户任务 - 使用注解
    @Insert("INSERT INTO user_task(employee_id, task_id, task_name, task_description, " +
            "task_type, points_value, status, accept_time, create_time) " +
            "VALUES(#{employeeId}, #{taskId}, #{taskName}, #{taskDescription}, " +
            "#{taskType}, #{pointsValue}, #{status}, #{acceptTime}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(UserTask userTask);

    // 根据ID获取用户任务实体
    @Select("SELECT * FROM user_task WHERE id = #{id}")
    UserTask getById(@Param("id") Long id);
}