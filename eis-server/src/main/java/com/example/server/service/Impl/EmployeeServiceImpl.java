package com.example.server.service.Impl;

import com.example.common.constant.DeleteConstant;
import com.example.common.constant.MessageConstant;
import com.example.common.constant.PointsConstant;
import com.example.common.constant.StatusConstant;
import com.example.common.context.BaseContext;
import com.example.common.exception.AccountLockedException;
import com.example.common.exception.PasswordEditErrorException;
import com.example.common.exception.PasswordErrorException;
import com.example.common.result.PageResult;
import com.example.pojo.dto.*;
import com.example.pojo.entity.Employee;
import com.example.pojo.vo.ProfileInfoVO;
import com.example.server.mapper.EmployeeMapper;
import com.example.server.service.EmployeeService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.security.auth.login.AccountNotFoundException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    @Autowired
    private EmployeeMapper employeeMapper;
    @Override
    public Employee login(EmployeeLoginDTO employeeLoginDTO) throws AccountNotFoundException {
        String username=employeeLoginDTO.getUsername();
        String password=employeeLoginDTO.getPassword();

        //1.根据用户名查询数据库
        Employee employee=employeeMapper.getByUsername(username);

        //2.处理各种异常情况(用户名不对、密码不对)
        if(employee==null){
            //账户不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        password= DigestUtils.md5DigestAsHex(password.getBytes());
        if(!password.equals(employee.getPassword()))
        {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }
        if(employee.getStatus()== StatusConstant.DISABLED){
            //账号被禁用
            throw new AccountLockedException(MessageConstant.ACCOUNT_DISABLED);
        }
        //3.返回实体对象
        return employee;
    }

    /**
     * 分页查询
     * @param pageQueryDTO
     * @return
     */
    @Override
    public PageResult list(PageQueryDTO pageQueryDTO) {
        Integer page = pageQueryDTO.getPage();
        Integer pageSize = pageQueryDTO.getPageSize();

        PageHelper.startPage(page,pageSize);
        Page<Employee> employeePage=employeeMapper.list(pageQueryDTO);
        long total = employeePage.getTotal();
        List<Employee> result = employeePage.getResult();

        return new PageResult(total,result);
    }

    /**
     * 修改员工信息
     * @param employeeDTO
     */
    @Override
    public void update(EmployeeDTO employeeDTO) {
        employeeDTO.setUpdateTime(LocalDateTime.now());
        employeeDTO.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.update(employeeDTO);
    }

    /**
     * 修改员工状态
     * @param id
     */
    @Override
    public void status(Long id) {
        Employee employee=employeeMapper.getById(id);
        EmployeeDTO employeeDTO=new EmployeeDTO();

        BeanUtils.copyProperties(employee,employeeDTO);
        if(employeeDTO.getStatus().equals(StatusConstant.DISABLED)){
            employeeDTO.setStatus(StatusConstant.ENABLED);
        }
        else {
            employeeDTO.setStatus(StatusConstant.DISABLED);
        }
        employeeDTO.setId(id);
        employeeDTO.setUpdateTime(LocalDateTime.now());
        employeeDTO.setUpdateUser(BaseContext.getCurrentId());

        employeeMapper.update(employeeDTO);
    }

    /**
     * 修改密码
     * @param passwordDTO
     */
    @Override
    public void password(PasswordDTO passwordDTO) {
        Long id = BaseContext.getCurrentId();
        Employee employee = employeeMapper.getById(id);
        String newPassword = passwordDTO.getNewPassword();
        String oldPassword = passwordDTO.getOldPassword();
        String password = employee.getPassword();
        if(password.equals(DigestUtils.md5DigestAsHex(oldPassword.getBytes()))){
            employee.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes()));
        }else
        {
            throw new PasswordEditErrorException(MessageConstant.PASSWORD_EDIT_ERROR);
        }
        EmployeeDTO employeeDTO=new EmployeeDTO();
        BeanUtils.copyProperties(employee,employeeDTO);
        employeeMapper.update(employeeDTO);
    }

    /**
     * 删除员工
     * @param id
     */
    @Override
    public void delete(Long id) {
        Employee employee=employeeMapper.getById(id);
        EmployeeDTO employeeDTO=new EmployeeDTO();
        BeanUtils.copyProperties(employee,employeeDTO);
        employeeDTO.setIsDeleted(DeleteConstant.IS_DELETE_Y);
        employeeDTO.setUpdateTime(LocalDateTime.now());
        employeeDTO.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.update(employeeDTO);
    }

    /**
     * 新增员工
     * @param employeeDTO
     */
    @Override
    public void add(EmployeeDTO employeeDTO) {
        String password = employeeDTO.getPassword();
        employeeDTO.setPassword(DigestUtils.md5DigestAsHex(password.getBytes()));
        employeeDTO.setIsDeleted(DeleteConstant.IS_DELETE_N);
        employeeDTO.setCreateUser(BaseContext.getCurrentId());
        employeeDTO.setCreateTime(LocalDateTime.now());
        employeeDTO.setUpdateTime(LocalDateTime.now());
        employeeDTO.setStatus(StatusConstant.ENABLED);
        employeeDTO.setPointsBalance(0L);
        employeeDTO.setEntryDate(LocalDate.now());
        employeeMapper.add(employeeDTO);
    }

    /**
     * 修改个人信息
     * @param profileDTO
     */
    @Override
    public void updateProfile(ProfileDTO profileDTO) {
        Long id = BaseContext.getCurrentId();

        EmployeeDTO employeeDTO=new EmployeeDTO();
        Employee employee= employeeMapper.getById(id);
        BeanUtils.copyProperties(employee,employeeDTO);

        String email = profileDTO.getEmail();
        String sex = profileDTO.getSex();
        String phone = profileDTO.getPhone();
        String realName = profileDTO.getRealName();

        employeeDTO.setUpdateTime(LocalDateTime.now());
        employeeDTO.setUpdateUser(id);
        employeeDTO.setEmail(email);
        employeeDTO.setSex(sex);
        employeeDTO.setPhone(phone);
        employeeDTO.setRealName(realName);

        employeeMapper.update(employeeDTO);

    }

    /**
     * 个人信息
     * @return
     */
    @Override
    public ProfileInfoVO profileInfo() {
        Long id = BaseContext.getCurrentId();
        Employee employee=employeeMapper.getById(id);
        ProfileInfoVO profileInfoVO=new ProfileInfoVO();
        BeanUtils.copyProperties(employee,profileInfoVO);
        return profileInfoVO;
    }

    /**
     * 搜索员工（支持姓名和工号）
     * @param keyword
     * @param page
     * @param pageSize
     * @return
     */
    @Override
    public PageResult searchEmployee(String keyword, Integer page, Integer pageSize) {
        PageHelper.startPage(page,pageSize);
        Page<Employee> employeePage=employeeMapper.searchEmployee(keyword);
        return new PageResult(employeePage.getTotal(),employeePage.getResult());
    }

    @Override
    public PageResult getDepartmentEmployees(PageQueryDTO pageQueryDTO) {
        Long currentId = BaseContext.getCurrentId();
        Employee currentEmployee = employeeMapper.getById(currentId);
        String department = currentEmployee.getDepartment();

        if (department == null || department.isEmpty()) {
            return new PageResult(0, new ArrayList<>());
        }

        Integer page = pageQueryDTO.getPage();
        Integer pageSize = pageQueryDTO.getPageSize();
        PageHelper.startPage(page, pageSize);
        Page<Employee> employeePage = employeeMapper.getDepartmentEmployees(pageQueryDTO, department);
        return new PageResult(employeePage.getTotal(), employeePage.getResult());
    }

}
