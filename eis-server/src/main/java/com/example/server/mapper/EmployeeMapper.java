package com.example.server.mapper;

import com.example.pojo.dto.EmployeeDTO;
import com.example.pojo.dto.PageQueryDTO;
import com.example.pojo.entity.Employee;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface EmployeeMapper {

    /**
     * 根据用户名查询数据库
     * @param username
     * @return
     */
    @Select("select * from employee where username=#{username}")
    Employee getByUsername(String username);

    /**
     * 分页查询
     * @param pageQueryDTO
     * @return
     */
    Page<Employee> list(PageQueryDTO pageQueryDTO);

    /**
     * 修改员工信息
     * @param employeeDTO
     */
    void update(EmployeeDTO employeeDTO);

    /**
     * 根据id获取员工信息
     *
     * @param id
     * @return
     */
    @Select("select * from employee where id=#{id}")
    Employee getById(Long id);

    /**
     * 新增员工
     * @param employeeDTO
     */
    @Insert("insert into employee(username, password, real_name, phone, sex, email, department, position, role, status, points_balance,entry_date, create_time, update_time, create_user, update_user, is_deleted)" +
            " values (#{username}, #{password}, #{realName}, #{phone}, #{sex}, #{email}, #{department}, #{position}, #{role}, #{status}, #{pointsBalance},#{entryDate},  #{createTime}, #{updateTime}, #{createUser}, #{updateUser}, #{isDeleted})")
    void add(EmployeeDTO employeeDTO);

    /**
     *搜索员工（支持姓名和工号
     * @param keyword
     * @return
     */
    Page<Employee> searchEmployee(String keyword);

    /**
     * 获取部门积分统计
     */
    List<Map<String, Object>> getDepartmentPointsStats();

    /**
     * 获取指定部门的所有员工（按积分降序）
     */
    @Select("SELECT id, real_name, points_balance FROM employee " +
            "WHERE department = #{department} AND status = 1 AND is_deleted = 0 " +
            "ORDER BY points_balance DESC")
    List<Map<String, Object>> getEmployeesByDepartment(@Param("department") String department);

    /**
     * 获取员工排名
     * @param limit 限制数量
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param type 积分类型（1-收入）
     */
    List<Map<String, Object>> getEmployeeRank(@Param("limit") Integer limit,
                                              @Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime,
                                              @Param("type") Integer type);

    /**
     * 部门经理：查询本部门员工列表
     * @param pageQueryDTO 分页参数
     * @param department 部门名称
     * @return
     */
    Page<Employee> getDepartmentEmployees(@Param("pageQueryDTO") PageQueryDTO pageQueryDTO,
                                          @Param("department") String department);
}