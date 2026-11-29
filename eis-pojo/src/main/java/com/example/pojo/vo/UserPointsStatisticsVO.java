package com.example.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class UserPointsStatisticsVO {

    private Integer income; //收入
    private Integer expense; //消费
    private Integer net; //净变化
}
