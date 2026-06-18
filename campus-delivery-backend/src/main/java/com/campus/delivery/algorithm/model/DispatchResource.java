package com.campus.delivery.algorithm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 调度资源 (算法层)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DispatchResource {

    private Long resourceId;

    private String name;

    private String code;

    /** ROBOT / CAR / DRONE */
    private String type;

    /** 当前位置 */
    private GeoPoint location;

    /** 电量 0-100 */
    private int battery;

    /** 最大载重 kg */
    private BigDecimal maxLoad;

    /** 当前已载重 kg */
    private BigDecimal currentLoad;

    /** 最大速度 m/s */
    private double maxSpeed;

    /** 是否空闲 (true=可分配) */
    private boolean idle;

    /**
     * 判断能否承担该订单
     */
    public boolean canTake(DispatchOrder order) {
        if (!idle) {
            return false;
        }
        // 电量阈值 20%
        if (battery < 20) {
            return false;
        }
        // 载重检查
        double orderWeight = order.getWeight() == null ? 0 : order.getWeight().doubleValue();
        double capacity = maxLoad == null ? 0 : maxLoad.doubleValue();
        double loaded = currentLoad == null ? 0 : currentLoad.doubleValue();
        return loaded + orderWeight <= capacity;
    }
}
