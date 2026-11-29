package com.example.pojo.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 *  员工信息DTO
 */
@Data
public class EmployeeDTO extends BaseDTO {

    private Long id;

    private String username;

    private String password;

    private String realName;

    private String phone;

    private String sex;

    private String email;

    private String department;

    private String position;

    private String role;  // EMPLOYEE, MANAGER, HR, ADMIN

    private Integer status; // 1-在职，0-离职

    private Long pointsBalance; // 当前积分余额

    private String avatar; // 头像

    private LocalDate entryDate; // 入职日期


}
