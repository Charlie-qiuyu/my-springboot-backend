package com.example.pojo.dto;

import lombok.Data;
import java.util.List;

@Data
public class UserTaskSubmitDTO {
    private String description;
    private List<String> attachments;  // 改为对象列表
}