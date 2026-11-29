package com.example.server.service;

import com.example.common.result.PageResult;
import com.example.pojo.dto.*;
import com.example.pojo.entity.Employee;
import com.example.pojo.vo.ProfileInfoVO;

import javax.security.auth.login.AccountNotFoundException;
import java.util.Map;

public interface EmployeeService {
    /**
     *登录
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO) throws AccountNotFoundException;

    /**
     * 分页查询
     * @param pageQueryDTO
     * @return
     */
    PageResult list(PageQueryDTO pageQueryDTO);

    /**
     * 修改员工信息
     * @param employeeDTO
     */
    void update(EmployeeDTO employeeDTO);

    /**
     * 修改员工状态
     * @param id
     */
    void status(Long id);

    /**
     * 修改密码
     * @param passwordDTO
     */
    void password(PasswordDTO passwordDTO);

    /**
     * 删除员工
     * @param id
     */
    void delete(Long id);

    /**
     * 新增员工
     * @param employeeDTO
     */
    void add(EmployeeDTO employeeDTO);

    /**
     * 修改个人信息
     * @param profileDTO
     */
    void updateProfile(ProfileDTO profileDTO);

    /**
     * 个人信息
     * @return
     */
    ProfileInfoVO profileInfo();

    /**
     * 搜索员工（支持姓名和工号）
     * @param keyword
     * @param page
     * @param pageSize
     * @return
     */
    PageResult searchEmployee(String keyword, Integer page, Integer pageSize);

    /**
     * 部门经理：获取本部门员工列表
     */
    PageResult getDepartmentEmployees(PageQueryDTO pageQueryDTO);


}
