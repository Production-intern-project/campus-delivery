package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 楼栋 (用于配送地址/楼栋选择，区别于 CampusBuilding 的3D场景楼栋)
 */
@Data
@TableName("building")
public class Building implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 楼栋名称 */
    private String name;

    /** 楼栋编码 */
    private String code;

    /**
     * 类型:
     * DORMITORY 宿舍
     * TEACHING 教学楼
     * LAB 实验楼
     */
    private String type;

    /** 纬度 */
    private Double latitude;

    /** 经度 */
    private Double longitude;

    /** 3D 场景 x 坐标 */
    private Double positionX;

    /** 3D 场景 z 坐标 */
    private Double positionZ;

    /** 楼层数 */
    private Integer floors;

    /** 是否有自提柜 */
    private Boolean hasCabinet;

    /** 是否有电梯 */
    private Boolean hasElevator;

    /** 关联的自提柜 ID */
    private Long cabinetId;

    /** 描述 */
    private String description;

    /** 状态: 1 启用 0 禁用 */
    private Integer status = 1;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
