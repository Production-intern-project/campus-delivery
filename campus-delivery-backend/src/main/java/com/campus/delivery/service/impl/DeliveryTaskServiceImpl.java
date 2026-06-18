package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.delivery.constants.DeliveryConstants;
import com.campus.delivery.entity.DeliveryTask;
import com.campus.delivery.mapper.DeliveryTaskMapper;
import com.campus.delivery.service.DeliveryTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 配送任务服务实现
 */
@Service
@RequiredArgsConstructor
public class DeliveryTaskServiceImpl implements DeliveryTaskService {

    private final DeliveryTaskMapper deliveryTaskMapper;

    @Override
    public DeliveryTask create(DeliveryTask task) {
        task.setStatus(DeliveryConstants.TASK_PENDING);
        deliveryTaskMapper.insert(task);
        return task;
    }

    @Override
    public DeliveryTask getByOrderId(Long orderId) {
        return deliveryTaskMapper.selectOne(
                new LambdaQueryWrapper<DeliveryTask>()
                        .eq(DeliveryTask::getOrderId, orderId)
                        .last("LIMIT 1"));
    }

    @Override
    public List<DeliveryTask> listActiveByResourceId(Long resourceId) {
        return deliveryTaskMapper.selectList(
                new LambdaQueryWrapper<DeliveryTask>()
                        .eq(DeliveryTask::getResourceId, resourceId)
                        .in(DeliveryTask::getStatus,
                                DeliveryConstants.TASK_ASSIGNED,
                                DeliveryConstants.TASK_PICKING_UP,
                                DeliveryConstants.TASK_IN_TRANSIT));
    }

    @Override
    public void updateStatus(Long taskId, String status) {
        DeliveryTask task = deliveryTaskMapper.selectById(taskId);
        if (task != null) {
            task.setStatus(status);
            if (DeliveryConstants.TASK_ASSIGNED.equals(status)) {
                task.setStartTime(LocalDateTime.now());
            }
            deliveryTaskMapper.updateById(task);
        }
    }

    @Override
    public void updateRoute(Long taskId, String actualRoute) {
        DeliveryTask task = deliveryTaskMapper.selectById(taskId);
        if (task != null) {
            task.setActualRoute(actualRoute);
            deliveryTaskMapper.updateById(task);
        }
    }

    @Override
    public void complete(Long taskId, Integer actualTime) {
        DeliveryTask task = deliveryTaskMapper.selectById(taskId);
        if (task != null) {
            task.setStatus(DeliveryConstants.TASK_COMPLETED);
            task.setActualTime(actualTime);
            task.setCompleteTime(LocalDateTime.now());
            deliveryTaskMapper.updateById(task);
        }
    }
}
