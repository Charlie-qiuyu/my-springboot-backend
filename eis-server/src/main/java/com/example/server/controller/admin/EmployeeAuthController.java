package com.example.server.controller.admin;

import com.example.common.context.BaseContext;
import com.example.common.result.Result;
import com.example.pojo.dto.EmployeeDTO;
import com.example.pojo.dto.PasswordDTO;
import com.example.pojo.dto.ProfileDTO;
import com.example.pojo.vo.ProfileInfoVO;
import com.example.server.service.EmployeeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/auth")
@Api(tags = "管理端个人中心")
@Slf4j
public class EmployeeAuthController {

    @Autowired
    private EmployeeService employeeService;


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
     * 个人信息修改
     * @param profileDTO
     * @return
     */
    @PutMapping("/profile")
    @ApiOperation("个人信息修改")
    public Result profile(@RequestBody ProfileDTO profileDTO){
        log.info("员工{}:个人信息修改",BaseContext.getCurrentId());
        employeeService.updateProfile(profileDTO);
        return Result.success();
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

}
