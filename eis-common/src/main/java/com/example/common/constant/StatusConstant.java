package com.example.common.constant;
/**
 * 状态常量
 */
public class StatusConstant {
    public static final Integer ENABLED = 1;   // 启用
    public static final Integer DISABLED = 0;  // 禁用

    public static final Integer REJECTED = -1;   // 已驳回
    public static final Integer APPROVED = 1;  // 已领取
    public static final Integer Reviewed = 2;  // 待审核
    public static final Integer completed= 3;  //审核通过任务完成

    public static final Integer TaskCancel=0;  //任务取消

    public static final Integer UNPAID = 0;    // 待兑换
    public static final Integer PAID = 1;      // 已兑换
    public static final Integer CANCELLED = 2; // 已取消
    public static final Integer COMPLETED = 3;   // 已完成（确认收货）
    public static final Integer PUTON=1;    //上架
    public static final Integer PUTOFF=0;   //下架
}
