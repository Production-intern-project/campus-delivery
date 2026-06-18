package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 食堂
 */
@Data
@TableName("cafeteria")
public class Cafeteria implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 食堂名称，如 "鄠邑校区学生一食堂" */
    private String name;

    private Double latitude;

    private Double longitude;

    private String description;

    /** 营业时间 */
    private String businessHours;

    /** 状态: 0 关闭 1 营业 */
    private Integer status;

    /** 配送地址坐标标签 (用于 3D 场景) */
    private String buildingCode;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
