package com.example.server.controller.admin;

import com.example.common.constant.JwtClaimsConstant;
import com.example.common.result.PageResult;
import com.example.common.result.Result;
import com.example.server.util.JwtUtil;
import com.example.pojo.dto.EmployeeDTO;
import com.example.pojo.dto.EmployeeLoginDTO;
import com.example.pojo.dto.PageQueryDTO;
import com.example.pojo.entity.Employee;
import com.example.pojo.vo.EmployeeLoginVO;
import com.example.server.properties.JwtProperties;
import com.example.server.service.EmployeeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.security.auth.login.AccountNotFoundException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/employee")
@Api(tags = "管理端员工")
@Slf4j
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 管理端登录
     * @param employeeLoginDTO
     * @return
     * @throws AccountNotFoundException
     */
    @PostMapping("/login")
    @ApiOperation("登录")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) throws AccountNotFoundException {
        log.info("管理端登录请求: {}", employeeLoginDTO);

        Employee employee = employeeService.login(employeeLoginDTO);

        // 登录成功后生成JWT令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        claims.put(JwtClaimsConstant.USERNAME, employee.getUsername());
        claims.put(JwtClaimsConstant.NAME, employee.getRealName());
        claims.put(JwtClaimsConstant.ROLE, employee.getRole());
        claims.put(JwtClaimsConstant.PHONE,employee.getPhone());
        claims.put(JwtClaimsConstant.EMAIL,employee.getEmail());

        // 修改这里：使用 adminSecretKey 而不是 userSecretKey
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),  // 改为 adminSecretKey
                jwtProperties.getAdminTtl(),        // 改为 adminTtl
                claims
        );

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .username(employee.getUsername())
                .realName(employee.getRealName())
                .role(employee.getRole())
                .token(token)
                .pointsBalance(employee.getPointsBalance())
                .department(employee.getDepartment())
                .position(employee.getPosition())
                .phone(employee.getPhone())
                .email(employee.getEmail())
                .build();
        return Result.success(employeeLoginVO);
    }

    /**
     * 分页查询
     * @param
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("员工分页查询")
    public Result<PageResult> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime
    ) {

        log.info("管理端员工分页查询：page={}, pageSize={}, keyword={}", page, pageSize, keyword);

        PageQueryDTO pageQueryDTO = new PageQueryDTO();
        pageQueryDTO.setPage(page);
        pageQueryDTO.setPageSize(pageSize);
        pageQueryDTO.setKeyword(keyword);
        pageQueryDTO.setDepartment(department);
        pageQueryDTO.setStatus(status);
        pageQueryDTO.setRole(role);
        pageQueryDTO.setStartTime(startTime);
        pageQueryDTO.setEndTime(endTime);

        PageResult pageResult = employeeService.list(pageQueryDTO);
        return Result.success(pageResult);
    }


    /**
     * 修改员工信息
     * @param employeeDTO
     * @return
     */
    @PutMapping("/update")
    @ApiOperation("修改员工信息")
    public Result update(@RequestBody EmployeeDTO employeeDTO){
        log.info("员工{}：修改信息为：{}",employeeDTO.getId(),employeeDTO);
        employeeService.update(employeeDTO);
        return Result.success();
    }

    /**
     * 修改员工状态
     * @param id
     * @return
     */
    @PutMapping("/status/{id}")
    @ApiOperation("修改员工状态")
    public Result status(@PathVariable Long id){
        log.info("员工{}:状态被修改",id);
        employeeService.status(id);
        return Result.success();
    }





    /**
     * 删除员工
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除员工")
    public Result delete(@PathVariable Long id){
        log.info("员工{}被删除",id);
        employeeService.delete(id);
        return Result.success();
    }

    /**
     * 新增员工
     * @param employeeDTO
     * @return
     */
    @PostMapping
    @ApiOperation(("新增员工"))
    public Result add(@RequestBody EmployeeDTO employeeDTO){
        log.info("新增员工：{}",employeeDTO);
        employeeService.add(employeeDTO);
        return Result.success();
    }

    /**
     * 搜索员工（用于积分发放对话框）
     * 支持按姓名或工号模糊搜索
     */
    @GetMapping("/search")
    @ApiOperation("搜索员工")
    public Result<PageResult> searchEmployees(
            @RequestParam(required = true) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        PageResult pageResult=employeeService.searchEmployee(keyword,page,pageSize);

        return Result.success(pageResult);
    }

}
