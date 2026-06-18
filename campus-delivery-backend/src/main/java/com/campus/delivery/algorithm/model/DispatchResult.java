package com.campus.delivery.algorithm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 调度结果 (一次 dispatch() 的完整产出)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DispatchResult {

    /** 使用的算法名称 */
    private String algorithm;

    /** 投入的资源路线列表 */
    private List<DeliveryRoute> routes;

    /** 总配送距离 (米) */
    private double totalDistance;

    /** 总耗时 (秒) */
    private int totalTime;

    /** 算法计算耗时 (毫秒) */
    private long computationTimeMs;

    /** 优化评分 0-100 (越低距离/时间，分越高) */
    private BigDecimal optimizationScore;

    /** 资源利用率 (%) */
    private BigDecimal resourceUtilization;

    /** 平均每单距离 (米) */
    private BigDecimal avgDistancePerOrder;

    /** 已分配订单数 */
    private int assignedCount;

    /** 未分配订单数 (无可用资源) */
    private int unassignedCount;

    /** 未分配订单号列表 */
    private List<String> unassignedOrders;

    /** 算法对比时附加的贪心算法结果 (仅对比模式有值) */
    private DispatchResult greedyResult;
}
