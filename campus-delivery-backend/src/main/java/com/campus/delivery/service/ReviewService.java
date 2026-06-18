package com.campus.delivery.service;

import com.campus.delivery.dto.request.ReviewRequest;
import com.campus.delivery.entity.Review;

import java.util.List;

/**
 * 评价服务
 */
public interface ReviewService {

    /**
     * 提交评价
     */
    Review submit(ReviewRequest request);

    /**
     * 按订单查询评价
     */
    Review getByOrderId(Long orderId);

    /**
     * 按用户查询评价列表
     */
    List<Review> listByUserId(Long userId);
}
