package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 校园建筑物 (3D 场景渲染数据源)
 */
@Data
@TableName("campus_building")
public class CampusBuilding implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 建筑名称，如 "鄠邑校区图书馆" */
    private String name;

    /**
     * 类型:
     * CAFETERIA 食堂
     * DORMITORY 宿舍
     * TEACHING 教学楼
     * LIBRARY 图书馆
     * GATE 校门
     * SQUARE 广场
     * STADIUM 体育场
     * LAB 实验楼
     */
    private String type;

    /** 真实经纬度 (用于 Cesium 卫星图叠加) */
    private Double latitude;

    private Double longitude;

    /** 3D 场景坐标 (相对校园中心，米)，用于 Three.js 渲染 */
    private Double positionX;

    private Double positionZ;

    /** 建筑宽度 (米) */
    private BigDecimal width;

    /** 建筑高度 (米) */
    private BigDecimal height;

    /** 建筑深度 (米) */
    private BigDecimal depth;

    /** 楼层数 */
    private Integer floors;

    /** 主体颜色 (十六进制，如 "#C8B28A") */
    private String color;

    /** 屋顶颜色 */
    private String roofColor;

    private String description;

    /** 额外模型参数 (JSON) */
    private String modelData;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;
}
