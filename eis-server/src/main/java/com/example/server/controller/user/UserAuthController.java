package com.example.server.controller.user;

import com.example.common.constant.JwtClaimsConstant;
import com.example.common.context.BaseContext;
import com.example.common.result.Result;
import com.example.server.util.JwtUtil;
import com.example.pojo.dto.EmployeeLoginDTO;
import com.example.pojo.dto.PasswordDTO;
import com.example.pojo.dto.ProfileDTO;
import com.example.pojo.entity.Employee;
import com.example.pojo.vo.EmployeeLoginVO;
import com.example.pojo.vo.ProfileInfoVO;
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
@RequestMapping("/user/auth")
@Api(tags = "用户端认证接口")
@Slf4j
public class UserAuthController {

    @Autowired
    EmployeeService employeeService;

    @Autowired
    JwtProperties jwtProperties;
    @PostMapping("/login")
    @ApiOperation("员工登录")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) throws AccountNotFoundException {
        log.info("员工端请求登录：{}",employeeLoginDTO);

        Employee employee=employeeService.login(employeeLoginDTO);
// 登录成功后生成JWT令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        claims.put(JwtClaimsConstant.USERNAME, employee.getUsername());
        claims.put(JwtClaimsConstant.NAME, employee.getRealName());
        claims.put(JwtClaimsConstant.ROLE, employee.getRole());

        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims);

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .username(employee.getUsername())
                .realName(employee.getRealName())
                .role(employee.getRole())
                .token(token)
                .pointsBalance(employee.getPointsBalance())
                .department(employee.getDepartment())
                .position(employee.getPosition())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .build();
        return Result.success(employeeLoginVO);
    }

    /**
     * 个体信息
     * @return
     */
    @GetMapping("/profile")
    @ApiOperation("个人信息")
    public Result<ProfileInfoVO> profileInfo(){
        ProfileInfoVO profileInfoVO=employeeService.profileInfo();
        return Result.success(profileInfoVO);
    }

    /**
     * 修改密码
     * @param passwordDTO
     * @return
     */
    @PutMapping("/password")
    @ApiOperation("修改密码")
    public Result password(@RequestBody PasswordDTO passwordDTO){
        log.info("员工{}：修改密码", BaseContext.getCurrentId());
        employeeService.password(passwordDTO);
        return Result.success();
    }

    /**
     * 修改个人信息
     * @param profileDTO
     * @return
     */
    @PutMapping("/profile")
    @ApiOperation("修改个人信息")
    public Result profile(@RequestBody ProfileDTO profileDTO){
        employeeService.updateProfile(profileDTO);
        return Result.success();
    }

    @PostMapping("/logout")
    @ApiOperation("退出登录")
    public Result<String> logout() {
        log.info("用户端退出登录");
        BaseContext.remove();
        return Result.success();
    }
}
