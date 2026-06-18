package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 自提柜格口
 */
@Data
@TableName("cabinet_slot")
public class CabinetSlot implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属柜机 ID */
    private Long cabinetId;

    /** 格口编码 */
    private String slotCode;

    /**
     * 格口类型:
     * SMALL 小
     * MEDIUM 中
     * LARGE 大
     */
    private String slotType;

    /**
     * 状态:
     * EMPTY 空闲
     * OCCUPIED 已占用
     * RESERVED 已预留
     * FAULT 故障
     */
    private String status;

    /** 关联订单 ID */
    private Long orderId;

    /** 取件码 (6位数字) */
    private String pickupCode;

    /** 开箱时间 */
    private LocalDateTime openTime;

    /** 过期时间 */
    private LocalDateTime expireTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
