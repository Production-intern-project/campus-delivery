package com.campus.delivery.service;

import com.campus.delivery.common.PageResult;
import com.campus.delivery.dto.request.ResourceQueryRequest;
import com.campus.delivery.entity.DeliveryResource;

import java.util.List;

/**
 * 配送资源服务
 */
public interface DeliveryResourceService {

    PageResult<DeliveryResource> page(ResourceQueryRequest request);

    List<DeliveryResource> listAll();

    /** 获取所有空闲资源 */
    List<DeliveryResource> listIdle();

    /** 按类型获取资源 */
    List<DeliveryResource> listByType(String type);

    DeliveryResource getById(Long id);

    DeliveryResource saveOrUpdate(DeliveryResource resource);

    /** 更新资源状态 */
    void updateStatus(Long id, String status);

    /** 更新资源位置 (3D 模拟用) */
    void updatePosition(Long id, Double positionX, Double positionZ,
                        Double latitude, Double longitude);

    /** 占用资源 (调度时) */
    void occupy(Long resourceId);

    /** 释放资源 (配送完成时) */
    void release(Long resourceId);
}
