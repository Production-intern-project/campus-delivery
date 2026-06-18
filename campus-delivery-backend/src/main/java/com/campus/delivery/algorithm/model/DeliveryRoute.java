package com.campus.delivery.algorithm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 配送路线 (资源 -> 取餐点 -> 送达点，含完整航点序列)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryRoute {

    /** 承运的资源 */
    private DispatchResource resource;

    /** 该资源本批次负责的订单 */
    private List<DispatchOrder> orders;

    /** 完整航点序列 (资源当前位置 -> 各取餐点 -> 各送达点) */
    private List<GeoPoint> waypoints;

    /** 路线总距离 (米) */
    private double totalDistance;

    /** 预计耗时 (秒) */
    private int estimatedTime;

    /**
     * 计算航点总距离 (用于评估路线优劣)
     */
    public static double routeDistance(List<GeoPoint> waypoints) {
        if (waypoints == null || waypoints.size() < 2) {
            return 0;
        }
        double sum = 0;
        for (int i = 1; i < waypoints.size(); i++) {
            sum += waypoints.get(i - 1).distance(waypoints.get(i));
        }
        return sum;
    }
}
