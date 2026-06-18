package com.campus.delivery.algorithm;

import com.campus.delivery.algorithm.model.DeliveryRoute;
import com.campus.delivery.algorithm.model.GeoPoint;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * 模拟退火优化器 (Simulated Annealing)
 * <p>
 * 在 TSP 贪心解的基础上，通过随机交换航点顺序来寻找更优路径。
 * 以一定概率接受较差的解，避免陷入局部最优。
 * <p>
 * 参数：
 * - initialTemp: 初始温度 (越高越容易接受差解)
 * - coolingRate: 降温系数 (0.95~0.999，越慢搜索越充分)
 * - minTemp: 最低温度 (停止条件)
 */
@Slf4j
public class SimulatedAnnealingOptimizer {

    private final double initialTemp;
    private final double coolingRate;
    private final double minTemp;
    private final int iterationsPerTemp;

    public SimulatedAnnealingOptimizer() {
        this(1000, 0.97, 1.0, 10);
    }

    public SimulatedAnnealingOptimizer(double initialTemp, double coolingRate,
                                       double minTemp, int iterationsPerTemp) {
        this.initialTemp = initialTemp;
        this.coolingRate = coolingRate;
        this.minTemp = minTemp;
        this.iterationsPerTemp = iterationsPerTemp;
    }

    /**
     * 对已有路径进行模拟退火优化
     *
     * @param route 初始路径 (通常来自 TSP 贪心解)
     * @return 优化后的路径
     */
    public List<GeoPoint> optimize(List<GeoPoint> route) {
        if (route == null || route.size() <= 2) {
            return route;
        }

        // 保留起点不动，只优化后续航点
        GeoPoint start = route.get(0);
        List<GeoPoint> current = new ArrayList<>(route.subList(1, route.size()));
        List<GeoPoint> best = new ArrayList<>(current);

        double currentDist = calcDistance(start, current);
        double bestDist = currentDist;

        Random random = new Random(42);
        double temp = initialTemp;

        while (temp > minTemp) {
            for (int i = 0; i < iterationsPerTemp; i++) {
                // 生成邻域解：随机交换两个位置 (2-opt)
                List<GeoPoint> neighbor = new ArrayList<>(current);
                int a = random.nextInt(neighbor.size());
                int b = random.nextInt(neighbor.size());
                if (a != b) {
                    // 2-opt: 反转 a 和 b 之间的子路径
                    int lo = Math.min(a, b);
                    int hi = Math.max(a, b);
                    while (lo < hi) {
                        Collections.swap(neighbor, lo, hi);
                        lo++;
                        hi--;
                    }
                }

                double neighborDist = calcDistance(start, neighbor);
                double delta = neighborDist - currentDist;

                // 接受准则：更优解直接接受；较差解以 exp(-delta/T) 的概率接受
                if (delta < 0 || random.nextDouble() < Math.exp(-delta / temp)) {
                    current = neighbor;
                    currentDist = neighborDist;

                    if (currentDist < bestDist) {
                        best = new ArrayList<>(current);
                        bestDist = currentDist;
                    }
                }
            }

            temp *= coolingRate;
        }

        // 组装完整路径
        List<GeoPoint> result = new ArrayList<>();
        result.add(start);
        result.addAll(best);

        log.info("模拟退火优化: 距离从 {:.1f} 优化到 {:.1f} 米, 优化率 {:.1f}%",
                calcDistance(start, new ArrayList<>(route.subList(1, route.size()))),
                bestDist,
                improvementRate(route, result));

        return result;
    }

    /**
     * 计算从起点经过所有航点的总距离
     */
    private double calcDistance(GeoPoint start, List<GeoPoint> points) {
        if (points.isEmpty()) return 0;
        double dist = start.distance(points.get(0));
        for (int i = 1; i < points.size(); i++) {
            dist += points.get(i - 1).distance(points.get(i));
        }
        return dist;
    }

    /**
     * 计算优化率
     */
    private double improvementRate(List<GeoPoint> original, List<GeoPoint> optimized) {
        double origDist = DeliveryRoute.routeDistance(original);
        double optDist = DeliveryRoute.routeDistance(optimized);
        if (origDist == 0) return 0;
        return (origDist - optDist) / origDist * 100;
    }
}
