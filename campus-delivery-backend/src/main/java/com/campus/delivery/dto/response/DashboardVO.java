package com.campus.delivery.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 看板统计数据响应
 */
@Data
public class DashboardVO {

    /** 今日订单总数 */
    private Long todayOrderCount;

    /** 今日营业额 */
    private BigDecimal todayRevenue;

    /** 待配送订单数 */
    private Long pendingDispatchCount;

    /** 进行中配送任务数 */
    private Long activeTaskCount;

    /** 配送资源总数 */
    private Long resourceTotal;

    /** 空闲资源数 */
    private Long resourceIdle;

    /** 平均配送时长 (秒) */
    private BigDecimal avgDeliveryTime;

    /** 订单完成率 % */
    private BigDecimal completionRate;

    /** 今日各状态订单分布 */
    private List<Map<String, Object>> orderStatusDistribution;

    /** 今日下单量按小时分布 */
    private List<Map<String, Object>> hourlyOrderTrend;

    /** 资源类型分布 */
    private List<Map<String, Object>> resourceTypeDistribution;
}
