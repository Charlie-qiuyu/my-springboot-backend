package com.example.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor  // 添加无参构造
@AllArgsConstructor // 添加全参构造
public class EmployeeLoginVO {
    private Long id;
    private String username;
    private String realName;
    private String role;
    private String token;
    private Long pointsBalance;
    private String department;
    private String position;
    private String email;
    private String phone;
}