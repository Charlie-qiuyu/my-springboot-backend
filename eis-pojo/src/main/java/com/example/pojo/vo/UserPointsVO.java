package com.example.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPointsVO {
    private Long currentBalance;  // 当前积分余额
    private Long totalEarned;     // 累计获得积分
    private Long totalSpent;      // 累计消费积分
    private Integer rank;         // 排名（可选）
}