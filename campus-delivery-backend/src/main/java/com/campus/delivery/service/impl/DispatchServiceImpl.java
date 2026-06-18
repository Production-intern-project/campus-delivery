package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.delivery.algorithm.DispatchEngine;
import com.campus.delivery.algorithm.model.*;
import com.campus.delivery.common.CoordinateUtil;
import com.campus.delivery.constants.DeliveryConstants;
import com.campus.delivery.entity.*;
import com.campus.delivery.mapper.*;
import com.campus.delivery.service.DispatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 调度服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DispatchServiceImpl implements DispatchService {

    private final DispatchEngine dispatchEngine;
    private final OrderMapper orderMapper;
    private final DeliveryResourceMapper deliveryResourceMapper;
    private final CafeteriaMapper cafeteriaMapper;
    private final CampusBuildingMapper campusBuildingMapper;
    private final DispatchRecordMapper dispatchRecordMapper;
    private final DeliveryTaskMapper deliveryTaskMapper;

    @Override
    public DispatchResult dispatch() {
        return dispatch(false);
    }

    @Override
    @Transactional
    public DispatchResult dispatch(boolean useSA) {
        // 获取待调度订单 (PAID 或 CONFIRMED 状态)
        List<Order> pendingOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .in(Order::getStatus,
                                DeliveryConstants.ORDER_PAID,
                                DeliveryConstants.ORDER_CONFIRMED));

        if (pendingOrders.isEmpty()) {
            log.info("无待调度订单");
            return DispatchResult.builder()
                    .algorithm(useSA ? "KMEANS_TSP_SA" : "KMEANS_TSP_GREEDY")
                    .routes(List.of())
                    .totalDistance(0)
                    .totalTime(0)
                    .computationTimeMs(0)
                    .optimizationScore(BigDecimal.ZERO)
                    .resourceUtilization(BigDecimal.ZERO)
                    .avgDistancePerOrder(BigDecimal.ZERO)
                    .assignedCount(0)
                    .unassignedCount(0)
                    .unassignedOrders(List.of())
                    .build();
        }

        // 获取可用配送资源
        List<DeliveryResource> idleResources = deliveryResourceMapper.selectList(
                new LambdaQueryWrapper<DeliveryResource>()
                        .eq(DeliveryResource::getStatus, DeliveryConstants.RESOURCE_IDLE)
                        .ge(DeliveryResource::getBattery, 20));

        // 转换为算法模型
        List<DispatchOrder> dispatchOrders = pendingOrders.stream()
                .map(this::toDispatchOrder)
                .collect(Collectors.toList());

        List<DispatchResource> dispatchResources = idleResources.stream()
                .map(this::toDispatchResource)
                .collect(Collectors.toList());

        // 执行调度
        DispatchResult result = dispatchEngine.dispatch(dispatchOrders, dispatchResources, useSA);

        // 保存调度记录
        saveDispatchRecord(result);

        // 更新订单和资源状态
        updateAfterDispatch(result);

        return result;
    }

    @Override
    public DispatchResult compareAlgorithms() {
        // 获取待调度订单 (不修改状态)
        List<Order> pendingOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .in(Order::getStatus,
                                DeliveryConstants.ORDER_PAID,
                                DeliveryConstants.ORDER_CONFIRMED));

        if (pendingOrders.isEmpty()) {
            log.info("无待调度订单，无法对比");
            return DispatchResult.builder()
                    .algorithm("COMPARE_NONE")
                    .routes(List.of())
                    .totalDistance(0)
                    .totalTime(0)
                    .computationTimeMs(0)
                    .optimizationScore(BigDecimal.ZERO)
                    .resourceUtilization(BigDecimal.ZERO)
                    .avgDistancePerOrder(BigDecimal.ZERO)
                    .assignedCount(0)
                    .unassignedCount(0)
                    .unassignedOrders(List.of())
                    .build();
        }

        // 获取可用资源
        List<DeliveryResource> idleResources = deliveryResourceMapper.selectList(
                new LambdaQueryWrapper<DeliveryResource>()
                        .eq(DeliveryResource::getStatus, DeliveryConstants.RESOURCE_IDLE)
                        .ge(DeliveryResource::getBattery, 20));

        // 转换为算法模型
        List<DispatchOrder> dispatchOrders = pendingOrders.stream()
                .map(this::toDispatchOrder)
                .collect(Collectors.toList());

        List<DispatchResource> dispatchResources = idleResources.stream()
                .map(this::toDispatchResource)
                .collect(Collectors.toList());

        // 贪心算法 (不更新数据库)
        DispatchResult greedyResult = dispatchEngine.dispatch(dispatchOrders, dispatchResources, false);

        // 模拟退火算法 (不更新数据库)
        DispatchResult saResult = dispatchEngine.dispatch(dispatchOrders, dispatchResources, true);

        // 记录对比日志
        log.info("算法对比 - 贪心: 距离={}, 评分={}; SA: 距离={}, 评分={}",
                greedyResult.getTotalDistance(), greedyResult.getOptimizationScore(),
                saResult.getTotalDistance(), saResult.getOptimizationScore());

        // 将贪心结果附加到SA结果中 (供前端对比)
        saResult.setGreedyResult(greedyResult);

        // 不更新数据库状态，仅返回对比结果
        return saResult;
    }

    // ========== 内部方法 ==========

    private DispatchOrder toDispatchOrder(Order order) {
        // 获取食堂坐标作为取餐点
        GeoPoint pickup = getCafeteriaPosition(order.getCafeteriaId());

        // 送达点: 优先使用订单的3D坐标，否则经纬度转3D坐标
        GeoPoint destination;
        if (order.getDeliveryLatitude() != null && order.getDeliveryLongitude() != null) {
            double[] coord = CoordinateUtil.toSceneCoord(order.getDeliveryLatitude(), order.getDeliveryLongitude());
            destination = GeoPoint.of(coord[0], coord[1]);
        } else {
            destination = GeoPoint.of(0, 0);
        }

        return DispatchOrder.builder()
                .orderId(order.getId())
                .orderNo(order.getOrderNo())
                .pickup(pickup)
                .destination(destination)
                .weight(BigDecimal.valueOf(1.0))
                .priority(1)
                .createdAt(order.getCreateTime() != null ?
                        order.getCreateTime().toEpochSecond(java.time.ZoneOffset.of("+8")) :
                        System.currentTimeMillis() / 1000)
                .build();
    }

    /**
     * 获取食堂在3D场景中的坐标
     * 优先从 campus_building 表查找，fallback 到食堂经纬度转换
     */
    private GeoPoint getCafeteriaPosition(Long cafeteriaId) {
        Cafeteria cafeteria = cafeteriaMapper.selectById(cafeteriaId);
        if (cafeteria == null) {
            return GeoPoint.of(0, 0);
        }

        // 优先从建筑表查找3D坐标
        CampusBuilding building = campusBuildingMapper.selectOne(
                new LambdaQueryWrapper<CampusBuilding>()
                        .eq(CampusBuilding::getName, cafeteria.getName())
                        .last("LIMIT 1"));

        if (building != null && building.getPositionX() != null && building.getPositionZ() != null) {
            return GeoPoint.of(building.getPositionX(), building.getPositionZ());
        }

        // Fallback: 食堂经纬度转3D坐标
        if (cafeteria.getLatitude() != null && cafeteria.getLongitude() != null) {
            double[] coord = CoordinateUtil.toSceneCoord(cafeteria.getLatitude(), cafeteria.getLongitude());
            return GeoPoint.of(coord[0], coord[1]);
        }

        return GeoPoint.of(0, 0);
    }

    private DispatchResource toDispatchResource(DeliveryResource resource) {
        GeoPoint location;
        // 优先使用3D场景坐标
        if (resource.getPositionX() != null && resource.getPositionZ() != null) {
            location = GeoPoint.of(resource.getPositionX(), resource.getPositionZ());
        } else if (resource.getCurrentLatitude() != null && resource.getCurrentLongitude() != null) {
            // Fallback: 经纬度转3D坐标
            double[] coord = CoordinateUtil.toSceneCoord(resource.getCurrentLatitude(), resource.getCurrentLongitude());
            location = GeoPoint.of(coord[0], coord[1]);
        } else {
            location = GeoPoint.of(0, 0);
        }

        return DispatchResource.builder()
                .resourceId(resource.getId())
                .name(resource.getName())
                .code(resource.getCode())
                .type(resource.getType())
                .location(location)
                .battery(resource.getBattery() != null ? resource.getBattery() : 100)
                .maxLoad(resource.getMaxLoad())
                .currentLoad(resource.getCurrentLoad())
                .maxSpeed(resource.getMaxSpeed() != null ? resource.getMaxSpeed().doubleValue() : 2.0)
                .idle(DeliveryConstants.RESOURCE_IDLE.equals(resource.getStatus()))
                .build();
    }

    private void saveDispatchRecord(DispatchResult result) {
        DispatchRecord record = new DispatchRecord();
        record.setBatchNo("BATCH_" + System.currentTimeMillis());
        record.setAlgorithm(result.getAlgorithm());
        record.setOrdersCount(result.getAssignedCount() + result.getUnassignedCount());
        record.setResourcesUsed(result.getRoutes() != null ? result.getRoutes().size() : 0);
        record.setTotalDistance((int) result.getTotalDistance());
        record.setTotalTime(result.getTotalTime());
        record.setComputationTimeMs(result.getComputationTimeMs());
        record.setOptimizationScore(result.getOptimizationScore());
        record.setResourceUtilization(result.getResourceUtilization());
        record.setAvgDistance(result.getAvgDistancePerOrder());
        dispatchRecordMapper.insert(record);
    }

    private void updateAfterDispatch(DispatchResult result) {
        if (result.getRoutes() == null) return;
        for (DeliveryRoute route : result.getRoutes()) {
            // 更新订单状态为 DISPATCHED
            for (DispatchOrder order : route.getOrders()) {
                Order entity = orderMapper.selectById(order.getOrderId());
                if (entity != null) {
                    entity.setStatus(DeliveryConstants.ORDER_DISPATCHED);
                    orderMapper.updateById(entity);
                }
            }
            // 更新资源状态为 BUSY
            DeliveryResource resource = deliveryResourceMapper.selectById(route.getResource().getResourceId());
            if (resource != null) {
                resource.setStatus(DeliveryConstants.RESOURCE_BUSY);
                deliveryResourceMapper.updateById(resource);
            }
        }
    }
}
