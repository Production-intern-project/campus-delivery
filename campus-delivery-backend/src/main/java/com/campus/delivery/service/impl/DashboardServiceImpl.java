package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.delivery.constants.DeliveryConstants;
import com.campus.delivery.dto.response.DashboardVO;
import com.campus.delivery.entity.DeliveryResource;
import com.campus.delivery.entity.DeliveryTask;
import com.campus.delivery.entity.Order;
import com.campus.delivery.mapper.DeliveryResourceMapper;
import com.campus.delivery.mapper.DeliveryTaskMapper;
import com.campus.delivery.mapper.OrderMapper;
import com.campus.delivery.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 看板统计服务实现
 */
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final OrderMapper orderMapper;
    private final DeliveryTaskMapper deliveryTaskMapper;
    private final DeliveryResourceMapper deliveryResourceMapper;

    @Override
    public DashboardVO getDashboard() {
        DashboardVO vo = new DashboardVO();
        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();

        // 今日订单总数
        Long todayOrderCount = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().ge(Order::getCreateTime, todayStart));
        vo.setTodayOrderCount(todayOrderCount);

        // 今日营业额 (已支付及之后状态的订单)
        List<Order> paidOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getCreateTime, todayStart)
                        .ne(Order::getStatus, DeliveryConstants.ORDER_PENDING)
                        .ne(Order::getStatus, DeliveryConstants.ORDER_CANCELLED));
        BigDecimal todayRevenue = paidOrders.stream()
                .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTodayRevenue(todayRevenue);

        // 待配送订单数
        Long pendingDispatchCount = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, DeliveryConstants.ORDER_CONFIRMED)
                        .or()
                        .eq(Order::getStatus, DeliveryConstants.ORDER_PREPARING));
        vo.setPendingDispatchCount(pendingDispatchCount);

        // 进行中配送任务数
        Long activeTaskCount = deliveryTaskMapper.selectCount(
                new LambdaQueryWrapper<DeliveryTask>()
                        .in(DeliveryTask::getStatus,
                                DeliveryConstants.TASK_ASSIGNED,
                                DeliveryConstants.TASK_PICKING_UP,
                                DeliveryConstants.TASK_IN_TRANSIT));
        vo.setActiveTaskCount(activeTaskCount);

        // 配送资源统计
        Long resourceTotal = deliveryResourceMapper.selectCount(null);
        Long resourceIdle = deliveryResourceMapper.selectCount(
                new LambdaQueryWrapper<DeliveryResource>()
                        .eq(DeliveryResource::getStatus, DeliveryConstants.RESOURCE_IDLE));
        vo.setResourceTotal(resourceTotal);
        vo.setResourceIdle(resourceIdle);

        // 平均配送时长
        List<DeliveryTask> completedTasks = deliveryTaskMapper.selectList(
                new LambdaQueryWrapper<DeliveryTask>()
                        .eq(DeliveryTask::getStatus, DeliveryConstants.TASK_COMPLETED)
                        .isNotNull(DeliveryTask::getActualTime));
        if (!completedTasks.isEmpty()) {
            double avg = completedTasks.stream()
                    .mapToInt(DeliveryTask::getActualTime)
                    .average().orElse(0);
            vo.setAvgDeliveryTime(BigDecimal.valueOf(avg).setScale(0, RoundingMode.HALF_UP));
        } else {
            vo.setAvgDeliveryTime(BigDecimal.ZERO);
        }

        // 订单完成率
        Long totalOrders = orderMapper.selectCount(null);
        Long completedOrders = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, DeliveryConstants.ORDER_COMPLETED));
        if (totalOrders > 0) {
            vo.setCompletionRate(BigDecimal.valueOf(completedOrders * 100.0 / totalOrders)
                    .setScale(1, RoundingMode.HALF_UP));
        } else {
            vo.setCompletionRate(BigDecimal.ZERO);
        }

        // 今日各状态订单分布（Java内存聚合，避免XML缺失）
        List<Order> todayOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().ge(Order::getCreateTime, todayStart));
        Map<String, Long> statusMap = todayOrders.stream()
                .collect(java.util.stream.Collectors.groupingBy(Order::getStatus, java.util.stream.Collectors.counting()));
        List<Map<String, Object>> statusDist = new ArrayList<>();
        if (statusMap.isEmpty()) {
            statusDist.add(Map.of("status", "PENDING", "count", 0L));
            statusDist.add(Map.of("status", "CONFIRMED", "count", 0L));
            statusDist.add(Map.of("status", "COMPLETED", "count", 0L));
        } else {
            statusMap.forEach((k, v) -> statusDist.add(Map.of("status", k, "count", v)));
        }
        vo.setOrderStatusDistribution(statusDist);

        // 今日下单量按小时分布（Java内存聚合）
        Map<Integer, Long> hourMap = todayOrders.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        o -> o.getCreateTime().getHour(), java.util.stream.Collectors.counting()));
        List<Map<String, Object>> hourlyTrend = new ArrayList<>();
        for (int h = 0; h < 24; h++) {
            hourlyTrend.add(Map.of("hour", h, "count", hourMap.getOrDefault(h, 0L)));
        }
        vo.setHourlyOrderTrend(hourlyTrend);

        // 资源类型分布
        List<Map<String, Object>> resourceTypeDist = new ArrayList<>();
        for (String type : List.of("ROBOT", "CAR", "DRONE")) {
            Long count = deliveryResourceMapper.selectCount(
                    new LambdaQueryWrapper<DeliveryResource>().eq(DeliveryResource::getType, type));
            Map<String, Object> item = Map.of("type", type, "count", count);
            resourceTypeDist.add(item);
        }
        vo.setResourceTypeDistribution(resourceTypeDist);

        return vo;
    }
}
