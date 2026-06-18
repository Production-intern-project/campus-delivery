package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配送资源 (机器人 / 无人车 / 无人机)
 */
@Data
@TableName("delivery_resource")
public class DeliveryResource implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 资源名称，如 "机器人小红" */
    private String name;

    /** 资源编码，如 ROBOT_001 */
    private String code;

    /** 类型: ROBOT 机器人 / CAR 无人车 / DRONE 无人机 */
    private String type;

    /**
     * 状态:
     * IDLE 空闲
     * BUSY 配送中
     * CHARGING 充电中
     * MAINTENANCE 维护中
     * OFFLINE 离线
     */
    private String status;

    /** 电量百分比 0-100 */
    private Integer battery;

    /** 最大载重 (kg) */
    private BigDecimal maxLoad;

    /** 当前载重 (kg) */
    private BigDecimal currentLoad;

    /** 最大速度 (m/s) */
    private BigDecimal maxSpeed;

    private Double currentLatitude;

    private Double currentLongitude;

    /** 当前 3D 场景中的 x 坐标 (米，相对校园中心) */
    private Double positionX;

    /** 当前 3D 场景中的 z 坐标 (米，相对校园中心) */
    private Double positionZ;

    /** 当前目标航点索引 (用于动画) */
    private Integer currentWaypointIndex;

    private Integer totalDeliveries;

    private BigDecimal successRate;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
