package com.campus.delivery.algorithm;

import com.campus.delivery.algorithm.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 调度引擎
 * <p>
 * 核心调度流程：
 * 1. 获取待调度订单和可用资源
 * 2. K-Means 聚类：按地理位置将订单分为 K 个簇 (K=可用资源数)
 * 3. 资源匹配：为每个簇分配合适的配送资源
 * 4. TSP 路径规划：为每个资源规划取餐→送达的最短路径
 * 5. 模拟退火优化：优化路径顺序
 * 6. 输出 DispatchResult
 */
@Slf4j
@Component
public class DispatchEngine {

    private final KMeansCluster kMeansCluster = new KMeansCluster(50);
    private final TSPGreedySolver tspSolver = new TSPGreedySolver();
    private final SimulatedAnnealingOptimizer saOptimizer = new SimulatedAnnealingOptimizer();

    /**
     * 执行调度 (K-Means + TSP 贪心)
     *
     * @param orders    待调度订单
     * @param resources 可用配送资源
     * @return 调度结果
     */
    public DispatchResult dispatch(List<DispatchOrder> orders,
                                   List<DispatchResource> resources) {
        return dispatch(orders, resources, false);
    }

    /**
     * 执行调度
     *
     * @param orders       待调度订单
     * @param resources    可用配送资源
     * @param useSAOptimize 是否使用模拟退火优化
     * @return 调度结果
     */
    public DispatchResult dispatch(List<DispatchOrder> orders,
                                   List<DispatchResource> resources,
                                   boolean useSAOptimize) {
        String algorithmName = useSAOptimize ? "KMEANS_TSP_SA" : "KMEANS_TSP_GREEDY";
        long startTime = System.currentTimeMillis();

        log.info("开始调度: {} 个订单, {} 个可用资源, 算法={}", orders.size(), resources.size(), algorithmName);

        if (orders == null || orders.isEmpty()) {
            return buildEmptyResult(algorithmName, System.currentTimeMillis() - startTime);
        }

        // 过滤可用资源
        List<DispatchResource> availableResources = resources.stream()
                .filter(DispatchResource::isIdle)
                .filter(r -> r.getBattery() >= 20)
                .collect(Collectors.toList());

        if (availableResources.isEmpty()) {
            log.warn("无可用配送资源");
            return buildNoResourceResult(orders, algorithmName, System.currentTimeMillis() - startTime);
        }

        // Step 1: K-Means 聚类
        int k = Math.min(availableResources.size(), orders.size());
        List<List<DispatchOrder>> clusters = kMeansCluster.cluster(orders, k);

        // Step 2: 资源匹配 + TSP 路径规划
        List<DeliveryRoute> routes = new ArrayList<>();
        List<DispatchOrder> unassignedOrders = new ArrayList<>();
        Set<Integer> usedResourceIndices = new HashSet<>();

        for (List<DispatchOrder> cluster : clusters) {
            // 为该簇选择最合适的资源
            DispatchResource bestResource = selectBestResource(cluster, availableResources, usedResourceIndices);

            if (bestResource == null) {
                // 没有可用资源了
                unassignedOrders.addAll(cluster);
                continue;
            }

            usedResourceIndices.add(availableResources.indexOf(bestResource));

            // Step 3: TSP 路径规划
            List<GeoPoint> waypoints = buildWaypoints(bestResource, cluster);
            List<GeoPoint> tspRoute = tspSolver.solve(bestResource.getLocation(), waypoints);

            // Step 4: 模拟退火优化 (可选)
            if (useSAOptimize && tspRoute.size() > 3) {
                tspRoute = saOptimizer.optimize(tspRoute);
            }

            // 计算路线距离和耗时
            double totalDist = DeliveryRoute.routeDistance(tspRoute);
            int estimatedTime = calcEstimatedTime(totalDist, bestResource);

            DeliveryRoute route = DeliveryRoute.builder()
                    .resource(bestResource)
                    .orders(cluster)
                    .waypoints(tspRoute)
                    .totalDistance(totalDist)
                    .estimatedTime(estimatedTime)
                    .build();
            routes.add(route);
        }

        long computationTime = System.currentTimeMillis() - startTime;

        // 构建结果
        return buildResult(algorithmName, routes, unassignedOrders,
                orders.size(), computationTime);
    }

    /**
     * 为订单簇选择最合适的资源
     * 策略：选择距离簇中心最近且能承载的空闲资源
     */
    private DispatchResource selectBestResource(List<DispatchOrder> cluster,
                                                List<DispatchResource> resources,
                                                Set<Integer> usedIndices) {
        // 计算簇中心
        double sumX = 0, sumZ = 0;
        for (DispatchOrder order : cluster) {
            GeoPoint center = getClusterCenter(order);
            sumX += center.getX();
            sumZ += center.getZ();
        }
        GeoPoint clusterCenter = new GeoPoint(sumX / cluster.size(), sumZ / cluster.size());

        // 计算簇的总重量
        double clusterWeight = cluster.stream()
                .mapToDouble(o -> o.getWeight() == null ? 0 : o.getWeight().doubleValue())
                .sum();

        DispatchResource best = null;
        double bestDist = Double.MAX_VALUE;

        for (int i = 0; i < resources.size(); i++) {
            if (usedIndices.contains(i)) continue;
            DispatchResource r = resources.get(i);
            // 检查载重
            double capacity = r.getMaxLoad() == null ? 0 : r.getMaxLoad().doubleValue();
            double loaded = r.getCurrentLoad() == null ? 0 : r.getCurrentLoad().doubleValue();
            if (loaded + clusterWeight > capacity) continue;

            double dist = r.getLocation().distance(clusterCenter);
            if (dist < bestDist) {
                bestDist = dist;
                best = r;
            }
        }

        return best;
    }

    /**
     * 构建航点列表：所有取餐点 + 所有送达点
     */
    private List<GeoPoint> buildWaypoints(DispatchResource resource, List<DispatchOrder> cluster) {
        List<GeoPoint> waypoints = new ArrayList<>();
        // 先取餐 (所有取餐点)
        for (DispatchOrder order : cluster) {
            if (order.getPickup() != null) {
                waypoints.add(order.getPickup());
            }
        }
        // 再送达 (所有送达点)
        for (DispatchOrder order : cluster) {
            if (order.getDestination() != null) {
                waypoints.add(order.getDestination());
            }
        }
        return waypoints;
    }

    /**
     * 估算配送耗时 (秒)
     */
    private int calcEstimatedTime(double distanceMeters, DispatchResource resource) {
        double speed = resource.getMaxSpeed();
        if (speed <= 0) speed = 2.0; // 默认 2 m/s
        // 加入 30% 的缓冲时间 (等电梯、避障等)
        return (int) (distanceMeters / speed * 1.3);
    }

    private GeoPoint getClusterCenter(DispatchOrder order) {
        if (order.getPickup() != null && order.getDestination() != null) {
            return new GeoPoint(
                    (order.getPickup().getX() + order.getDestination().getX()) / 2,
                    (order.getPickup().getZ() + order.getDestination().getZ()) / 2
            );
        }
        return order.getDestination() != null ? order.getDestination() :
                (order.getPickup() != null ? order.getPickup() : new GeoPoint(0, 0));
    }

    private DispatchResult buildEmptyResult(String algorithm, long computationTimeMs) {
        return DispatchResult.builder()
                .algorithm(algorithm)
                .routes(Collections.emptyList())
                .totalDistance(0)
                .totalTime(0)
                .computationTimeMs(computationTimeMs)
                .optimizationScore(BigDecimal.ZERO)
                .resourceUtilization(BigDecimal.ZERO)
                .avgDistancePerOrder(BigDecimal.ZERO)
                .assignedCount(0)
                .unassignedCount(0)
                .unassignedOrders(Collections.emptyList())
                .build();
    }

    private DispatchResult buildNoResourceResult(List<DispatchOrder> orders, String algorithm, long computationTimeMs) {
        return DispatchResult.builder()
                .algorithm(algorithm)
                .routes(Collections.emptyList())
                .totalDistance(0)
                .totalTime(0)
                .computationTimeMs(computationTimeMs)
                .optimizationScore(BigDecimal.ZERO)
                .resourceUtilization(BigDecimal.ZERO)
                .avgDistancePerOrder(BigDecimal.ZERO)
                .assignedCount(0)
                .unassignedCount(orders.size())
                .unassignedOrders(orders.stream().map(DispatchOrder::getOrderNo).collect(Collectors.toList()))
                .build();
    }

    private DispatchResult buildResult(String algorithm, List<DeliveryRoute> routes,
                                       List<DispatchOrder> unassignedOrders,
                                       int totalOrders, long computationTimeMs) {
        double totalDist = routes.stream().mapToDouble(DeliveryRoute::getTotalDistance).sum();
        int totalTime = routes.stream().mapToInt(DeliveryRoute::getEstimatedTime).sum();
        int assignedCount = routes.stream().mapToInt(r -> r.getOrders().size()).sum();
        int unassignedCount = unassignedOrders.size();

        // 优化评分 (基于平均距离，距离越短分越高)
        double avgDist = assignedCount > 0 ? totalDist / assignedCount : 0;
        // 评分公式：100 - min(avgDist / 10, 80)，最低20分
        double score = Math.max(20, 100 - Math.min(avgDist / 10, 80));

        // 资源利用率
        int usedResources = routes.size();
        double utilization = totalOrders > 0 ? (assignedCount * 100.0 / totalOrders) : 0;

        return DispatchResult.builder()
                .algorithm(algorithm)
                .routes(routes)
                .totalDistance(totalDist)
                .totalTime(totalTime)
                .computationTimeMs(computationTimeMs)
                .optimizationScore(BigDecimal.valueOf(score).setScale(1, RoundingMode.HALF_UP))
                .resourceUtilization(BigDecimal.valueOf(utilization).setScale(1, RoundingMode.HALF_UP))
                .avgDistancePerOrder(BigDecimal.valueOf(avgDist).setScale(1, RoundingMode.HALF_UP))
                .assignedCount(assignedCount)
                .unassignedCount(unassignedCount)
                .unassignedOrders(unassignedOrders.stream()
                        .map(DispatchOrder::getOrderNo).collect(Collectors.toList()))
                .build();
    }
}
