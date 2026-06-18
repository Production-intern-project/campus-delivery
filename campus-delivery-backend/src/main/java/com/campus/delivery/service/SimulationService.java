package com.campus.delivery.service;

/**
 * 配送模拟服务
 * <p>
 * 模拟配送过程：调度后自动推进订单状态和资源位置，
 * 通过 WebSocket 实时推送给前端3D场景。
 */
public interface SimulationService {

    /**
     * 启动配送模拟 (调度完成后调用)
     * 自动推进: DISPATCHED → IN_TRANSIT → DELIVERED → COMPLETED
     */
    void startSimulation();

    /**
     * 获取模拟状态
     */
    boolean isRunning();

    /**
     * 停止模拟
     */
    void stopSimulation();

    /**
     * 推送资源位置 (定时任务)
     */
    void pushResourceLocations();
}
