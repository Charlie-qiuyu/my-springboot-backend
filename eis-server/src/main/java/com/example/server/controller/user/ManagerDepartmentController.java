package com.example.server.controller.user;

import com.example.common.context.BaseContext;
import com.example.common.result.PageResult;
import com.example.common.result.Result;
import com.example.pojo.dto.PageQueryDTO;
import com.example.pojo.entity.Employee;
import com.example.pojo.vo.DepartmentStatsVO;
import com.example.pojo.vo.EmployeePointsVO;
import com.example.server.mapper.EmployeeMapper;
import com.example.server.service.EmployeeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user/department")
@Api(tags = "部门经理接口")
@Slf4j
public class ManagerDepartmentController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 获取本部门员工列表
     */
    @GetMapping("/employees")
    @ApiOperation("获取本部门员工列表")
    public Result<PageResult> getDepartmentEmployees(PageQueryDTO pageQueryDTO) {
        log.info("部门经理获取本部门员工列表: {}", pageQueryDTO);
        PageResult result = employeeService.getDepartmentEmployees(pageQueryDTO);
        return Result.success(result);
    }

    /**
     * 获取本部门员工详情
     */
    @GetMapping("/employee/{id}")
    @ApiOperation("获取本部门员工详情")
    public Result<Employee> getEmployeeDetail(@PathVariable Long id) {
        log.info("部门经理获取员工详情: id={}", id);
        Long currentId = BaseContext.getCurrentId();
        Employee currentEmployee = employeeMapper.getById(currentId);
        Employee targetEmployee = employeeMapper.getById(id);

        // 检查是否同部门
        if (targetEmployee == null || !targetEmployee.getDepartment().equals(currentEmployee.getDepartment())) {
            return Result.error("无权查看其他部门员工信息");
        }

        return Result.success(targetEmployee);
    }
}