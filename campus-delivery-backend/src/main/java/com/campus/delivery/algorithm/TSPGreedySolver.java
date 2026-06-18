package com.campus.delivery.algorithm;

import com.campus.delivery.algorithm.model.DeliveryRoute;
import com.campus.delivery.algorithm.model.GeoPoint;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * TSP 贪心求解器 (最近邻算法)
 * <p>
 * 给定一组航点，从起点出发，每次选择距离当前位置最近的未访问点，
 * 直到所有点都被访问。时间复杂度 O(n^2)。
 * <p>
 * 用于：
 * - 单个配送资源在取餐点和送达点之间的路径规划
 * - 作为模拟退火的初始解
 */
@Slf4j
public class TSPGreedySolver {

    /**
     * 求解 TSP 路径
     *
     * @param start  起始点 (资源当前位置)
     * @param points 需要访问的所有点 (取餐点 + 送达点)
     * @return 按访问顺序排列的航点列表
     */
    public List<GeoPoint> solve(GeoPoint start, List<GeoPoint> points) {
        if (points == null || points.isEmpty()) {
            return start != null ? List.of(start) : Collections.emptyList();
        }

        List<GeoPoint> route = new ArrayList<>();
        List<GeoPoint> remaining = new ArrayList<>(points);

        GeoPoint current = start != null ? start : remaining.remove(0);
        route.add(current);

        while (!remaining.isEmpty()) {
            // 找到距离当前点最近的未访问点
            int nearestIdx = 0;
            double nearestDist = current.distance(remaining.get(0));
            for (int i = 1; i < remaining.size(); i++) {
                double d = current.distance(remaining.get(i));
                if (d < nearestDist) {
                    nearestDist = d;
                    nearestIdx = i;
                }
            }
            current = remaining.remove(nearestIdx);
            route.add(current);
        }

        log.debug("TSP 贪心求解: {} 个航点, 总距离 {} 米",
                route.size(), String.format("%.1f", DeliveryRoute.routeDistance(route)));
        return route;
    }

    /**
     * 计算路径总距离
     */
    public static double totalDistance(List<GeoPoint> route) {
        return DeliveryRoute.routeDistance(route);
    }
}
