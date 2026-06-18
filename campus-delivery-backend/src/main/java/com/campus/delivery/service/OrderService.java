package com.campus.delivery.service;

import com.campus.delivery.common.PageResult;
import com.campus.delivery.dto.request.CreateOrderRequest;
import com.campus.delivery.dto.request.OrderQueryRequest;
import com.campus.delivery.dto.response.OrderVO;

/**
 * 订单服务
 */
public interface OrderService {

    /**
     * 学生下单
     */
    OrderVO createOrder(CreateOrderRequest request);

    /**
     * 支付 (模拟支付)
     */
    OrderVO payOrder(Long orderId);

    /**
     * 取消订单
     */
    void cancelOrder(Long orderId);

    /**
     * 确认订单 (食堂接单)
     */
    OrderVO confirmOrder(Long orderId);

    /**
     * 分页查询
     */
    PageResult<OrderVO> page(OrderQueryRequest request);

    /**
     * 订单详情
     */
    OrderVO detail(Long id);

    /**
     * 按订单号查询
     */
    OrderVO detailByOrderNo(String orderNo);

    /**
     * 更新订单状态 (内部调用)
     */
    void updateStatus(Long orderId, String status);
}
