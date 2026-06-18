package com.campus.delivery.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 用户评价请求
 */
@Data
public class ReviewRequest {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /** 总体评分 1-5 */
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低1分")
    @Max(value = 5, message = "评分最高5分")
    private Integer rating;

    /** 菜品评分 1-5 */
    private Integer dishRating;

    /** 配送评分 1-5 */
    private Integer deliveryRating;

    /** 评价内容 */
    private String comment;
}
