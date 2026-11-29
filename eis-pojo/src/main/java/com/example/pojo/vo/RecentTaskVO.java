package com.example.pojo.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RecentTaskVO {

    private Long id;

    private String taskName;

    private Long pointsValue;

    private Integer status;

    private String statusName;

    private LocalDateTime createTime;
}