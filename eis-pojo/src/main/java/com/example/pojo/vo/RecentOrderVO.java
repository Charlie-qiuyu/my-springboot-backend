package com.example.pojo.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RecentOrderVO {

    private Long id;

    private String orderNo;

    private String productName;

    private Long pointsCost;

    private Integer status;

    private String statusName;

    private LocalDateTime createTime;
}