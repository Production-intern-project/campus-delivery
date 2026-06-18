package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.delivery.common.UserContext;
import com.campus.delivery.dto.request.ReviewRequest;
import com.campus.delivery.entity.DeliveryTask;
import com.campus.delivery.entity.Order;
import com.campus.delivery.entity.Review;
import com.campus.delivery.exception.BusinessException;
import com.campus.delivery.mapper.DeliveryTaskMapper;
import com.campus.delivery.mapper.OrderMapper;
import com.campus.delivery.mapper.ReviewMapper;
import com.campus.delivery.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评价服务实现
 */
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final DeliveryTaskMapper deliveryTaskMapper;

    @Override
    public Review submit(ReviewRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        // 校验订单
        Order order = orderMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("只能评价自己的订单");
        }
        // 检查是否已评价
        Review existing = getByOrderId(request.getOrderId());
        if (existing != null) {
            throw new BusinessException("该订单已评价");
        }
        // 获取配送资源ID
        Long resourceId = null;
        DeliveryTask task = deliveryTaskMapper.selectOne(
                new LambdaQueryWrapper<DeliveryTask>()
                        .eq(DeliveryTask::getOrderId, request.getOrderId())
                        .last("LIMIT 1"));
        if (task != null) {
            resourceId = task.getResourceId();
        }

        Review review = new Review();
        review.setOrderId(request.getOrderId());
        review.setUserId(userId);
        review.setRating(request.getRating());
        review.setDishRating(request.getDishRating());
        review.setDeliveryRating(request.getDeliveryRating());
        review.setComment(request.getComment());
        review.setResourceId(resourceId);
        reviewMapper.insert(review);
        return review;
    }

    @Override
    public Review getByOrderId(Long orderId) {
        return reviewMapper.selectOne(
                new LambdaQueryWrapper<Review>().eq(Review::getOrderId, orderId));
    }

    @Override
    public List<Review> listByUserId(Long userId) {
        return reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getUserId, userId)
                        .orderByDesc(Review::getCreateTime));
    }
}
