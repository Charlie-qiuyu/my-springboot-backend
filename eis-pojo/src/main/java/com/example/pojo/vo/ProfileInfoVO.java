package com.example.pojo.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ProfileInfoVO {

    private String username;

    private String phone;

    private String email;

    private LocalDate entryDate;

    private String avatar;

    private String realName;

    private String position;

    private String department;

    private Long pointsBalance;
}
