package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.delivery.algorithm.model.GeoPoint;
import com.campus.delivery.constants.DeliveryConstants;
import com.campus.delivery.entity.DeliveryResource;
import com.campus.delivery.entity.DeliveryTask;
import com.campus.delivery.entity.Order;
import com.campus.delivery.mapper.DeliveryResourceMapper;
import com.campus.delivery.mapper.DeliveryTaskMapper;
import com.campus.delivery.mapper.OrderMapper;
import com.campus.delivery.service.SimulationService;
import com.campus.delivery.websocket.DeliveryWebSocketHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 配送模拟服务实现
 * <p>
 * 定时任务每秒推送资源位置，异步线程推进订单状态。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SimulationServiceImpl implements SimulationService {

    private final OrderMapper orderMapper;
    private final DeliveryTaskMapper deliveryTaskMapper;
    private final DeliveryResourceMapper deliveryResourceMapper;
    private final DeliveryWebSocketHandler wsHandler;
    private final ObjectMapper objectMapper;

    @Value("${campus.simulation.speed-multiplier:10}")
    private int speedMultiplier;

    private final AtomicBoolean running = new AtomicBoolean(false);

    @Override
    @Async
    public void startSimulation() {
        if (!running.compareAndSet(false, true)) {
            log.info("模拟已在运行中");
            return;
        }
        log.info("配送模拟启动，速度倍率: {}x", speedMultiplier);

        try {
            // 推进 DISPATCHED → IN_TRANSIT
            advanceStatus(DeliveryConstants.ORDER_DISPATCHED, DeliveryConstants.ORDER_IN_TRANSIT);

            // 模拟配送过程 (等待一段时间)
            Thread.sleep(5000L * speedMultiplier / 10);

            // 推进 IN_TRANSIT → DELIVERED
            advanceStatus(DeliveryConstants.ORDER_IN_TRANSIT, DeliveryConstants.ORDER_DELIVERED);

            Thread.sleep(2000L * speedMultiplier / 10);

            // 推进 DELIVERED → COMPLETED
            advanceStatus(DeliveryConstants.ORDER_DELIVERED, DeliveryConstants.ORDER_COMPLETED);

            // 释放资源
            releaseBusyResources();

            log.info("配送模拟完成");
        } catch (InterruptedException e) {
            log.info("模拟被中断");
            Thread.currentThread().interrupt();
        } finally {
            running.set(false);
        }
    }

    @Override
    public boolean isRunning() {
        return running.get();
    }

    @Override
    public void stopSimulation() {
        running.set(false);
    }

    /**
     * 定时推送资源位置 (每秒)
     */
    @Scheduled(fixedRate = 1000)
    public void pushResourceLocations() {
        List<DeliveryResource> busyResources = deliveryResourceMapper.selectList(
                new LambdaQueryWrapper<DeliveryResource>()
                        .eq(DeliveryResource::getStatus, DeliveryConstants.RESOURCE_BUSY));

        if (busyResources.isEmpty()) return;

        List<Map<String, Object>> locations = new ArrayList<>();
        for (DeliveryResource r : busyResources) {
            // 模拟位置移动 (小幅度随机偏移)
            double dx = (Math.random() - 0.5) * 10;
            double dz = (Math.random() - 0.5) * 10;
            double newX = (r.getPositionX() != null ? r.getPositionX() : 0) + dx;
            double newZ = (r.getPositionZ() != null ? r.getPositionZ() : 0) + dz;

            r.setPositionX(newX);
            r.setPositionZ(newZ);
            deliveryResourceMapper.updateById(r);

            Map<String, Object> loc = new HashMap<>();
            loc.put("resourceId", r.getId());
            loc.put("name", r.getName());
            loc.put("type", r.getType());
            loc.put("x", newX);
            loc.put("z", newZ);
            loc.put("battery", r.getBattery());
            locations.add(loc);
        }

        wsHandler.pushResourceLocation(locations);
    }

    private void advanceStatus(String fromStatus, String toStatus) {
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getStatus, fromStatus));

        for (Order order : orders) {
            order.setStatus(toStatus);
            if (DeliveryConstants.ORDER_DELIVERED.equals(toStatus)) {
                order.setActualDeliveryTime(LocalDateTime.now());
            }
            orderMapper.updateById(order);

            // WebSocket 推送订单状态变更
            wsHandler.pushOrderStatus(order.getId(), toStatus);

            // 更新配送任务状态
            if (DeliveryConstants.ORDER_DELIVERED.equals(toStatus)) {
                DeliveryTask task = deliveryTaskMapper.selectOne(
                        new LambdaQueryWrapper<DeliveryTask>()
                                .eq(DeliveryTask::getOrderId, order.getId())
                                .last("LIMIT 1"));
                if (task != null) {
                    task.setStatus(DeliveryConstants.TASK_COMPLETED);
                    task.setCompleteTime(LocalDateTime.now());
                    task.setActualTime(task.getEstimatedTime());
                    deliveryTaskMapper.updateById(task);
                }
            }
        }

        if (!orders.isEmpty()) {
            log.info("状态推进: {} → {}, 共 {} 个订单", fromStatus, toStatus, orders.size());
        }
    }

    private void releaseBusyResources() {
        List<DeliveryResource> busyResources = deliveryResourceMapper.selectList(
                new LambdaQueryWrapper<DeliveryResource>()
                        .eq(DeliveryResource::getStatus, DeliveryConstants.RESOURCE_BUSY));

        for (DeliveryResource r : busyResources) {
            r.setStatus(DeliveryConstants.RESOURCE_IDLE);
            r.setTotalDeliveries(r.getTotalDeliveries() != null ? r.getTotalDeliveries() + 1 : 1);
            deliveryResourceMapper.updateById(r);
        }

        if (!busyResources.isEmpty()) {
            log.info("释放 {} 个配送资源", busyResources.size());
        }
    }
}
