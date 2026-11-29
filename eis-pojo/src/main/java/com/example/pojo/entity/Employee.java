package com.example.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 员工实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Employee extends BaseEntity{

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

    private Integer isDeleted;//是否存在
}
