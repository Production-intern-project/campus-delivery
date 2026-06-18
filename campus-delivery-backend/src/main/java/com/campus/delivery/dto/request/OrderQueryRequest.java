package com.campus.delivery.dto.request;

import lombok.Data;

/**
 * 订单查询请求
 */
@Data
public class OrderQueryRequest {

    /** 订单号 (模糊搜索) */
    private String orderNo;

    /** 用户 ID */
    private Long userId;

    /** 食堂 ID */
    private Long cafeteriaId;

    /** 订单状态 */
    private String status;

    /** 页码，从 1 开始 */
    private Integer current = 1;

    /** 每页大小 */
    private Integer size = 10;
}
