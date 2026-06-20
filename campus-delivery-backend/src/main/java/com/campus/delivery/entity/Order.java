package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单 (注意: order 是 SQL 关键字，使用 @TableName 显式指定表名)
 */
@Data
@TableName("`order`")
public class Order implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 (唯一) */
    private String orderNo;

    private Long userId;

    private Long cafeteriaId;

    private BigDecimal totalAmount;

    private BigDecimal deliveryFee;

    /**
     * 订单状态:
     * PENDING 待支付
     * PAID 已支付
     * CONFIRMED 已确认
     * PREPARING 制作中
     * DISPATCHED 已调度
     * IN_TRANSIT 配送中
     * DELIVERED 已送达
     * COMPLETED 已完成
     * CANCELLED 已取消
     */
    private String status;

    private String deliveryAddress;

    private Double deliveryLatitude;

    private Double deliveryLongitude;

    private String receiverName;

    private String receiverPhone;

    private String remark;

    /** 支付方式: WECHAT / MOCK */
    private String paymentMethod;

    private LocalDateTime paymentTime;

    private LocalDateTime estimatedDeliveryTime;

    private LocalDateTime actualDeliveryTime;

    /** 配送方式: toCabinet/toBuilding/byDrone/selfPickup */
    @TableField("ship_method")
    private String shipMethod;

    /** 用餐方式: 1-外卖 2-自取 3-无人机 4-堂食 */
    @TableField("dining_type")
    private Integer diningType;

    /** 取餐码 */
    @TableField("pickup_code")
    private String pickupCode;

    /** 关联格口ID */
    @TableField("slot_id")
    private Long slotId;

    /** 关联柜子ID */
    @TableField("cabinet_id")
    private Long cabinetId;

    /** 关联楼栋ID */
    @TableField(exist = false)
    private Long buildingId;

    /** 楼层 */
    @TableField(exist = false)
    private String floorNum;

    /** 房间号 */
    @TableField(exist = false)
    private String roomNumber;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
