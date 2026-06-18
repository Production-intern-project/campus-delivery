package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.delivery.common.PageResult;
import com.campus.delivery.constants.DeliveryConstants;
import com.campus.delivery.dto.request.ResourceQueryRequest;
import com.campus.delivery.entity.DeliveryResource;
import com.campus.delivery.exception.BusinessException;
import com.campus.delivery.mapper.DeliveryResourceMapper;
import com.campus.delivery.service.DeliveryResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 配送资源服务实现
 */
@Service
@RequiredArgsConstructor
public class DeliveryResourceServiceImpl implements DeliveryResourceService {

    private final DeliveryResourceMapper deliveryResourceMapper;

    @Override
    public PageResult<DeliveryResource> page(ResourceQueryRequest request) {
        LambdaQueryWrapper<DeliveryResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(request.getType() != null, DeliveryResource::getType, request.getType())
                .eq(request.getStatus() != null, DeliveryResource::getStatus, request.getStatus())
                .orderByAsc(DeliveryResource::getId);
        Page<DeliveryResource> page = deliveryResourceMapper.selectPage(
                new Page<>(request.getCurrent(), request.getSize()), wrapper);
        return PageResult.of(page);
    }

    @Override
    public List<DeliveryResource> listAll() {
        return deliveryResourceMapper.selectList(null);
    }

    @Override
    public List<DeliveryResource> listIdle() {
        return deliveryResourceMapper.selectList(
                new LambdaQueryWrapper<DeliveryResource>()
                        .eq(DeliveryResource::getStatus, DeliveryConstants.RESOURCE_IDLE)
        );
    }

    @Override
    public List<DeliveryResource> listByType(String type) {
        return deliveryResourceMapper.selectList(
                new LambdaQueryWrapper<DeliveryResource>()
                        .eq(DeliveryResource::getType, type)
        );
    }

    @Override
    public DeliveryResource getById(Long id) {
        return deliveryResourceMapper.selectById(id);
    }

    @Override
    public DeliveryResource saveOrUpdate(DeliveryResource resource) {
        if (resource.getId() == null) {
            deliveryResourceMapper.insert(resource);
        } else {
            deliveryResourceMapper.updateById(resource);
        }
        return resource;
    }

    @Override
    public void updateStatus(Long id, String status) {
        DeliveryResource resource = deliveryResourceMapper.selectById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        resource.setStatus(status);
        deliveryResourceMapper.updateById(resource);
    }

    @Override
    public void updatePosition(Long id, Double positionX, Double positionZ,
                               Double latitude, Double longitude) {
        DeliveryResource resource = deliveryResourceMapper.selectById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        resource.setPositionX(positionX);
        resource.setPositionZ(positionZ);
        resource.setCurrentLatitude(latitude);
        resource.setCurrentLongitude(longitude);
        deliveryResourceMapper.updateById(resource);
    }

    @Override
    public void occupy(Long resourceId) {
        DeliveryResource resource = deliveryResourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        if (!DeliveryConstants.RESOURCE_IDLE.equals(resource.getStatus())) {
            throw new BusinessException("资源非空闲状态，无法占用");
        }
        resource.setStatus(DeliveryConstants.RESOURCE_BUSY);
        deliveryResourceMapper.updateById(resource);
    }

    @Override
    public void release(Long resourceId) {
        DeliveryResource resource = deliveryResourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        resource.setStatus(DeliveryConstants.RESOURCE_IDLE);
        // 增加配送次数
        if (resource.getTotalDeliveries() != null) {
            resource.setTotalDeliveries(resource.getTotalDeliveries() + 1);
        } else {
            resource.setTotalDeliveries(1);
        }
        deliveryResourceMapper.updateById(resource);
    }
}
