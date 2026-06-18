package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 自提柜
 */
@Data
@TableName("cabinet")
public class Cabinet implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 柜机名称 */
    private String name;

    /** 柜机编码 */
    private String code;

    /** 安装位置描述 */
    private String location;

    /** 纬度 */
    private Double latitude;

    /** 经度 */
    private Double longitude;

    /** 3D 场景 x 坐标 */
    private Double positionX;

    /** 3D 场景 z 坐标 */
    private Double positionZ;

    /** 总格口数 */
    private Integer totalSlots;

    /** 可用格口数 */
    private Integer availableSlots;

    /**
     * 状态:
     * ONLINE 在线
     * OFFLINE 离线
     * MAINTENANCE 维护中
     */
    private String status;

    /** 是否具备消毒功能 */
    private Boolean hasDisinfection;

    /** 是否具备加热功能 */
    private Boolean hasHeating;

    /** 所属楼栋 ID */
    private Long buildingId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
