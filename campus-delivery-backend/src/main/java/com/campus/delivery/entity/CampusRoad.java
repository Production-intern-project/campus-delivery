package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 校园道路 (路径规划使用，构建校园路网图)
 */
@Data
@TableName("campus_road")
public class CampusRoad implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 道路类型: MAIN_PATH 主路 / SECONDARY_PATH 支路 / BUILDING_ENTRANCE 入口 */
    private String roadType;

    /** 起点 3D 坐标 (米) */
    private Double startX;

    private Double startZ;

    /** 终点 3D 坐标 (米) */
    private Double endX;

    private Double endZ;

    /** 起点经纬度 (可选) */
    private Double startLatitude;

    private Double startLongitude;

    /** 终点经纬度 (可选) */
    private Double endLatitude;

    private Double endLongitude;

    /** 距离 (米) */
    private Integer distanceMeters;

    /** 允许的配送方式，逗号分隔，如 "ROBOT,CAR,DRONE" */
    private String allowedTypes;

    /** 权重 (1-10，值越大优先级越低，用于路径规划) */
    private Integer weight;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;
}
