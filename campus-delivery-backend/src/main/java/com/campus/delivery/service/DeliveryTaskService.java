package com.campus.delivery.service;

import com.campus.delivery.entity.DeliveryTask;

import java.util.List;

/**
 * 配送任务服务
 */
public interface DeliveryTaskService {

    /**
     * 创建配送任务
     */
    DeliveryTask create(DeliveryTask task);

    /**
     * 按订单查询任务
     */
    DeliveryTask getByOrderId(Long orderId);

    /**
     * 按资源查询进行中的任务
     */
    List<DeliveryTask> listActiveByResourceId(Long resourceId);

    /**
     * 更新任务状态
     */
    void updateStatus(Long taskId, String status);

    /**
     * 更新任务路线
     */
    void updateRoute(Long taskId, String actualRoute);

    /**
     * 完成任务
     */
    void complete(Long taskId, Integer actualTime);
}
