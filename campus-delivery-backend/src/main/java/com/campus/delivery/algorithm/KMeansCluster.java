package com.campus.delivery.algorithm;

import com.campus.delivery.algorithm.model.DispatchOrder;
import com.campus.delivery.algorithm.model.GeoPoint;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

/**
 * K-Means 聚类算法
 * <p>
 * 将待配送订单按地理位置聚类为 K 个簇，每个簇由一个配送资源负责。
 * 聚类目标：最小化簇内订单到簇中心的距离之和。
 * <p>
 * 步骤：
 * 1. 选择 K 个初始质心 (K-Means++ 初始化)
 * 2. 将每个订单分配到最近的质心
 * 3. 重新计算每个簇的质心
 * 4. 重复 2-3 直到收敛或达到最大迭代次数
 */
@Slf4j
public class KMeansCluster {

    private final int maxIterations;

    public KMeansCluster() {
        this(50);
    }

    public KMeansCluster(int maxIterations) {
        this.maxIterations = maxIterations;
    }

    /**
     * 对订单列表执行 K-Means 聚类
     *
     * @param orders 待聚类订单
     * @param k      簇数量 (通常等于可用资源数)
     * @return 聚类结果，每个 List<DispatchOrder> 是一个簇
     */
    public List<List<DispatchOrder>> cluster(List<DispatchOrder> orders, int k) {
        if (orders == null || orders.isEmpty()) {
            return Collections.emptyList();
        }
        if (k <= 0) {
            k = 1;
        }
        // 如果订单数少于 k，则每个订单一个簇
        if (orders.size() <= k) {
            return orders.stream().map(Collections::singletonList)
                    .collect(Collectors.toList());
        }

        // K-Means++ 初始化质心
        List<GeoPoint> centroids = initCentroidsKMeansPP(orders, k);

        // 订单到簇的分配
        int[] assignment = new int[orders.size()];

        // 迭代
        for (int iter = 0; iter < maxIterations; iter++) {
            boolean changed = false;

            // 分配每个订单到最近的质心
            for (int i = 0; i < orders.size(); i++) {
                int nearest = findNearestCentroid(getOrderCenter(orders.get(i)), centroids);
                if (assignment[i] != nearest) {
                    assignment[i] = nearest;
                    changed = true;
                }
            }

            // 如果没有变化，收敛
            if (!changed) {
                log.debug("K-Means 收敛于第 {} 次迭代", iter + 1);
                break;
            }

            // 更新质心
            centroids = updateCentroids(orders, assignment, k);
        }

        // 构建结果
        List<List<DispatchOrder>> clusters = new ArrayList<>();
        for (int c = 0; c < k; c++) {
            clusters.add(new ArrayList<>());
        }
        for (int i = 0; i < orders.size(); i++) {
            clusters.get(assignment[i]).add(orders.get(i));
        }

        // 移除空簇
        clusters.removeIf(List::isEmpty);

        log.info("K-Means 聚类完成: {} 个订单分为 {} 个簇", orders.size(), clusters.size());
        return clusters;
    }

    /**
     * K-Means++ 初始化：选择彼此尽量远的初始质心
     */
    private List<GeoPoint> initCentroidsKMeansPP(List<DispatchOrder> orders, int k) {
        List<GeoPoint> centroids = new ArrayList<>();
        Random random = new Random(42);

        // 随机选择第一个质心
        DispatchOrder first = orders.get(random.nextInt(orders.size()));
        centroids.add(getOrderCenter(first));

        for (int c = 1; c < k; c++) {
            // 计算每个订单到最近已选质心的距离
            double[] distances = new double[orders.size()];
            double totalDist = 0;
            for (int i = 0; i < orders.size(); i++) {
                GeoPoint center = getOrderCenter(orders.get(i));
                double minDist = Double.MAX_VALUE;
                for (GeoPoint centroid : centroids) {
                    double d = center.distance(centroid);
                    minDist = Math.min(minDist, d);
                }
                distances[i] = minDist * minDist; // 距离平方作为概率权重
                totalDist += distances[i];
            }

            // 按距离加权随机选择下一个质心
            double r = random.nextDouble() * totalDist;
            double cumulative = 0;
            for (int i = 0; i < orders.size(); i++) {
                cumulative += distances[i];
                if (cumulative >= r) {
                    centroids.add(getOrderCenter(orders.get(i)));
                    break;
                }
            }
        }

        return centroids;
    }

    /**
     * 找到距离给定点最近的质心索引
     */
    private int findNearestCentroid(GeoPoint point, List<GeoPoint> centroids) {
        int nearest = 0;
        double minDist = point.distance(centroids.get(0));
        for (int i = 1; i < centroids.size(); i++) {
            double d = point.distance(centroids.get(i));
            if (d < minDist) {
                minDist = d;
                nearest = i;
            }
        }
        return nearest;
    }

    /**
     * 更新每个簇的质心 (取簇内所有订单中心的均值)
     */
    private List<GeoPoint> updateCentroids(List<DispatchOrder> orders, int[] assignment, int k) {
        List<GeoPoint> newCentroids = new ArrayList<>();
        for (int c = 0; c < k; c++) {
            double sumX = 0, sumZ = 0;
            int count = 0;
            for (int i = 0; i < orders.size(); i++) {
                if (assignment[i] == c) {
                    GeoPoint center = getOrderCenter(orders.get(i));
                    sumX += center.getX();
                    sumZ += center.getZ();
                    count++;
                }
            }
            if (count > 0) {
                newCentroids.add(new GeoPoint(sumX / count, sumZ / count));
            } else {
                // 空簇，保持原位
                newCentroids.add(new GeoPoint(0, 0));
            }
        }
        return newCentroids;
    }

    /**
     * 获取订单的中心点 (取餐点和送达点的中点)
     */
    private GeoPoint getOrderCenter(DispatchOrder order) {
        if (order.getPickup() != null && order.getDestination() != null) {
            return new GeoPoint(
                    (order.getPickup().getX() + order.getDestination().getX()) / 2,
                    (order.getPickup().getZ() + order.getDestination().getZ()) / 2
            );
        }
        if (order.getDestination() != null) {
            return order.getDestination();
        }
        if (order.getPickup() != null) {
            return order.getPickup();
        }
        return new GeoPoint(0, 0);
    }
}
