package com.example.pojo.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserPointStatisticsVO {

    private Long totalEarned;  //当前累计获得积分
    private Long totalSpent;   //当前累计消费积分
    private Long currentBalance;  //当前积分余额
    private Integer rank;  //当前排名;
}
