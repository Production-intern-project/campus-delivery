package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.delivery.common.PageResult;
import com.campus.delivery.common.UserContext;
import com.campus.delivery.constants.DeliveryConstants;
import com.campus.delivery.dto.request.CreateOrderRequest;
import com.campus.delivery.dto.request.OrderQueryRequest;
import com.campus.delivery.dto.response.OrderVO;
import com.campus.delivery.entity.*;
import com.campus.delivery.exception.BusinessException;
import com.campus.delivery.mapper.*;
import com.campus.delivery.service.OrderService;
import com.campus.delivery.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final DishService dishService;
    private final CafeteriaMapper cafeteriaMapper;
    private final DeliveryTaskMapper deliveryTaskMapper;
    private final DeliveryResourceMapper deliveryResourceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(CreateOrderRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        // 计算总金额 & 扣减库存
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CreateOrderRequest.OrderItemDTO item : request.getItems()) {
            Dish dish = dishService.getById(item.getDishId());
            if (dish == null) {
                throw new BusinessException("菜品不存在: " + item.getDishId());
            }
            if (dish.getStatus() != 1) {
                throw new BusinessException("菜品已下架: " + dish.getName());
            }
            if (dish.getStock() < item.getQuantity()) {
                throw new BusinessException("菜品库存不足: " + dish.getName());
            }
            totalAmount = totalAmount.add(dish.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        // 扣减库存
        for (CreateOrderRequest.OrderItemDTO item : request.getItems()) {
            dishService.reduceStock(item.getDishId(), item.getQuantity());
        }

        // 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setCafeteriaId(request.getCafeteriaId());
        order.setTotalAmount(totalAmount);
        order.setDeliveryFee(DeliveryConstants.DEFAULT_DELIVERY_FEE);
        order.setStatus(DeliveryConstants.ORDER_PENDING);
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setDeliveryLatitude(request.getDeliveryLatitude());
        order.setDeliveryLongitude(request.getDeliveryLongitude());
        order.setReceiverName(request.getReceiverName());
        order.setReceiverPhone(request.getReceiverPhone());
        order.setRemark(request.getRemark());
        order.setPaymentMethod(request.getPaymentMethod());
        orderMapper.insert(order);

        // 创建订单明细
        for (CreateOrderRequest.OrderItemDTO item : request.getItems()) {
            Dish dish = dishService.getById(item.getDishId());
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setDishId(dish.getId());
            orderItem.setDishName(dish.getName());
            orderItem.setPrice(dish.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setSubtotal(dish.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            orderItemMapper.insert(orderItem);
        }

        return toOrderVO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO payOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!DeliveryConstants.ORDER_PENDING.equals(order.getStatus())) {
            throw new BusinessException("订单状态异常，无法支付");
        }
        // 校验是否本人订单
        Long userId = UserContext.getUserId();
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        order.setStatus(DeliveryConstants.ORDER_PAID);
        order.setPaymentTime(LocalDateTime.now());
        order.setPaymentMethod(order.getPaymentMethod() == null ? "MOCK" : order.getPaymentMethod());
        orderMapper.updateById(order);
        return toOrderVO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        // 只有 PENDING 和 PAID 状态可以取消
        if (!DeliveryConstants.ORDER_PENDING.equals(order.getStatus())
                && !DeliveryConstants.ORDER_PAID.equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不可取消");
        }
        Long userId = UserContext.getUserId();
        if (!order.getUserId().equals(userId) && !UserContext.isAdmin()) {
            throw new BusinessException("无权取消此订单");
        }
        order.setStatus(DeliveryConstants.ORDER_CANCELLED);
        orderMapper.updateById(order);

        // 回滚库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            dishService.restoreStock(item.getDishId(), item.getQuantity());
        }
    }

    @Override
    public OrderVO confirmOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!DeliveryConstants.ORDER_PAID.equals(order.getStatus())) {
            throw new BusinessException("订单状态异常，无法确认");
        }
        order.setStatus(DeliveryConstants.ORDER_CONFIRMED);
        orderMapper.updateById(order);
        return toOrderVO(order);
    }

    @Override
    public PageResult<OrderVO> page(OrderQueryRequest request) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(request.getOrderNo() != null, Order::getOrderNo, request.getOrderNo())
                .eq(request.getUserId() != null, Order::getUserId, request.getUserId())
                .eq(request.getCafeteriaId() != null, Order::getCafeteriaId, request.getCafeteriaId())
                .eq(request.getStatus() != null, Order::getStatus, request.getStatus())
                .orderByDesc(Order::getCreateTime);
        Page<Order> page = orderMapper.selectPage(
                new Page<>(request.getCurrent(), request.getSize()), wrapper);
        // 转换
        PageResult<OrderVO> result = new PageResult<>();
        result.setTotal(page.getTotal());
        result.setSize(page.getSize());
        result.setCurrent(page.getCurrent());
        result.setPages(page.getPages());
        result.setRecords(page.getRecords().stream().map(this::toOrderVO).collect(Collectors.toList()));
        return result;
    }

    @Override
    public OrderVO detail(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return toOrderVO(order);
    }

    @Override
    public OrderVO detailByOrderNo(String orderNo) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return toOrderVO(order);
    }

    @Override
    public void updateStatus(Long orderId, String status) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        order.setStatus(status);
        if (DeliveryConstants.ORDER_DELIVERED.equals(status)) {
            order.setActualDeliveryTime(LocalDateTime.now());
        }
        orderMapper.updateById(order);
    }

    // ========== 内部方法 ==========

    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int rand = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "CD" + date + rand;
    }

    private OrderVO toOrderVO(Order order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setCafeteriaId(order.getCafeteriaId());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setDeliveryFee(order.getDeliveryFee());
        vo.setStatus(order.getStatus());
        vo.setStatusText(DeliveryConstants.orderStatusText(order.getStatus()));
        vo.setDeliveryAddress(order.getDeliveryAddress());
        vo.setDeliveryLatitude(order.getDeliveryLatitude());
        vo.setDeliveryLongitude(order.getDeliveryLongitude());
        vo.setReceiverName(order.getReceiverName());
        vo.setReceiverPhone(order.getReceiverPhone());
        vo.setRemark(order.getRemark());
        vo.setPaymentMethod(order.getPaymentMethod());
        vo.setPaymentTime(order.getPaymentTime());
        vo.setEstimatedDeliveryTime(order.getEstimatedDeliveryTime());
        vo.setActualDeliveryTime(order.getActualDeliveryTime());
        vo.setCreateTime(order.getCreateTime());
        vo.setUpdateTime(order.getUpdateTime());

        // 食堂名称
        Cafeteria cafeteria = cafeteriaMapper.selectById(order.getCafeteriaId());
        if (cafeteria != null) {
            vo.setCafeteriaName(cafeteria.getName());
        }

        // 订单明细
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        vo.setItems(items.stream().map(item -> {
            OrderVO.OrderItemVO itemVO = new OrderVO.OrderItemVO();
            itemVO.setId(item.getId());
            itemVO.setDishId(item.getDishId());
            itemVO.setDishName(item.getDishName());
            itemVO.setPrice(item.getPrice());
            itemVO.setQuantity(item.getQuantity());
            itemVO.setSubtotal(item.getSubtotal());
            return itemVO;
        }).collect(Collectors.toList()));

        // 配送任务
        DeliveryTask task = deliveryTaskMapper.selectOne(
                new LambdaQueryWrapper<DeliveryTask>().eq(DeliveryTask::getOrderId, order.getId()).last("LIMIT 1"));
        if (task != null) {
            OrderVO.DeliveryTaskVO taskVO = new OrderVO.DeliveryTaskVO();
            taskVO.setId(task.getId());
            taskVO.setResourceId(task.getResourceId());
            taskVO.setStatus(task.getStatus());
            taskVO.setDistanceMeters(task.getDistanceMeters());
            taskVO.setEstimatedTime(task.getEstimatedTime());
            taskVO.setAlgorithmUsed(task.getAlgorithmUsed());
            // 资源名称和类型
            DeliveryResource resource = deliveryResourceMapper.selectById(task.getResourceId());
            if (resource != null) {
                taskVO.setResourceName(resource.getName());
                taskVO.setResourceType(resource.getType());
            }
            vo.setTask(taskVO);
        }

        return vo;
    }
}
