package com.campus.delivery.algorithm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 调度订单 (算法层使用，与 entity 解耦)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DispatchOrder {

    /** 数据库订单 id */
    private Long orderId;

    /** 订单号 */
    private String orderNo;

    /** 食堂(取餐点)坐标 */
    private GeoPoint pickup;

    /** 宿舍(送达点)坐标 */
    private GeoPoint destination;

    /** 订单重量 (kg)，用于判断资源能否承载 */
    private BigDecimal weight;

    /** 优先级 1-5，5 最高 (紧急订单) */
    private int priority;

    /** 创建时间戳 */
    private long createdAt;

    /**
     * 建议的配送方式 (根据距离/重量自动判定)
     *  - 近距离 / 楼内  -> ROBOT
     *  - 多件 / 集中区 -> CAR
     *  - 紧急高优先    -> DRONE
     */
    public String suggestType() {
        double dist = pickup.distance(destination);
        if (priority >= 4) {
            return "DRONE";
        }
        if (weight != null && weight.doubleValue() > 5) {
            return "CAR";
        }
        if (dist > 600) {
            return "CAR";
        }
        return "ROBOT";
    }
}
