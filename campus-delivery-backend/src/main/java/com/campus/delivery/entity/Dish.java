package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品
 */
@Data
@TableName("dish")
public class Dish implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long cafeteriaId;

    private String name;

    private BigDecimal price;

    private String description;

    private String imageUrl;

    /** 分类: 主食/小吃/饮品/套餐 */
    private String category;

    private Integer stock;

    private Integer salesCount;

    private BigDecimal rating;

    /** 状态: 0 下架 1 上架 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
