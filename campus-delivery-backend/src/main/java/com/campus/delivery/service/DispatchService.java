package com.campus.delivery.service;

import com.campus.delivery.algorithm.model.DispatchResult;

/**
 * 调度服务
 */
public interface DispatchService {

    /**
     * 执行智能调度 (K-Means + TSP 贪心)
     */
    DispatchResult dispatch();

    /**
     * 执行智能调度 (指定算法)
     *
     * @param useSA 是否使用模拟退火优化
     */
    DispatchResult dispatch(boolean useSA);

    /**
     * 多算法对比调度 (同时运行贪心和模拟退火，返回对比结果)
     */
    DispatchResult compareAlgorithms();
}
