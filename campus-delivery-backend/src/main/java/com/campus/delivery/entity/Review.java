package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户评价
 */
@Data
@TableName("review")
public class Review implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long userId;

    /** 总体评分 1-5 */
    private Integer rating;

    /** 菜品评分 1-5 */
    private Integer dishRating;

    /** 配送评分 1-5 */
    private Integer deliveryRating;

    private String comment;

    /** 评价中携带的配送资源 id (便于按资源统计评分) */
    private Long resourceId;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;
}
