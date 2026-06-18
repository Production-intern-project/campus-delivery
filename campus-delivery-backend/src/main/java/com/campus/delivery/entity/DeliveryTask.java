package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 配送任务 (一笔订单一个任务，分配给一个配送资源)
 */
@Data
@TableName("delivery_task")
public class DeliveryTask implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long resourceId;

    /**
     * 任务状态:
     * PENDING 待执行
     * ASSIGNED 已分配
     * PICKING_UP 取餐中
     * IN_TRANSIT 配送中
     * ARRIVED 已到达
     * COMPLETED 已完成
     * FAILED 失败
     */
    private String status;

    /** 取餐地址 (食堂) */
    private String pickupAddress;

    private Double pickupLatitude;

    private Double pickupLongitude;

    /** 送餐地址 (宿舍) */
    private String deliveryAddress;

    private Double deliveryLatitude;

    private Double deliveryLongitude;

    /** 规划路线 (JSON: 坐标点数组，用于 3D 动画绘制) */
    private String plannedRoute;

    /** 实际已走路线 (JSON) */
    private String actualRoute;

    /** 使用的调度算法 */
    private String algorithmUsed;

    /** 配送距离 (米) */
    private Integer distanceMeters;

    /** 预计耗时 (秒) */
    private Integer estimatedTime;

    /** 实际耗时 (秒) */
    private Integer actualTime;

    private LocalDateTime startTime;

    private LocalDateTime completeTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
