package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.delivery.common.PageResult;
import com.campus.delivery.dto.request.DishQueryRequest;
import com.campus.delivery.entity.Dish;
import com.campus.delivery.exception.BusinessException;
import com.campus.delivery.mapper.DishMapper;
import com.campus.delivery.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 菜品服务实现
 */
@Service
@RequiredArgsConstructor
public class DishServiceImpl implements DishService {

    private final DishMapper dishMapper;

    @Override
    public PageResult<Dish> page(DishQueryRequest request) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(request.getCafeteriaId() != null, Dish::getCafeteriaId, request.getCafeteriaId())
                .like(request.getName() != null, Dish::getName, request.getName())
                .eq(request.getCategory() != null, Dish::getCategory, request.getCategory())
                .eq(request.getStatus() != null, Dish::getStatus, request.getStatus())
                .orderByDesc(Dish::getSalesCount);
        Page<Dish> page = dishMapper.selectPage(
                new Page<>(request.getCurrent(), request.getSize()), wrapper);
        return PageResult.of(page);
    }

    @Override
    public List<Dish> listByCafeteria(Long cafeteriaId) {
        return dishMapper.selectList(
                new LambdaQueryWrapper<Dish>()
                        .eq(Dish::getCafeteriaId, cafeteriaId)
                        .eq(Dish::getStatus, 1)
                        .orderByDesc(Dish::getSalesCount)
        );
    }

    @Override
    public Dish getById(Long id) {
        return dishMapper.selectById(id);
    }

    @Override
    public Dish saveOrUpdate(Dish dish) {
        if (dish.getId() == null) {
            dishMapper.insert(dish);
        } else {
            dishMapper.updateById(dish);
        }
        return dish;
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException("菜品不存在");
        }
        dish.setStatus(status);
        dishMapper.updateById(dish);
    }

    @Override
    public void reduceStock(Long dishId, int quantity) {
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null) {
            throw new BusinessException("菜品不存在");
        }
        if (dish.getStock() < quantity) {
            throw new BusinessException("菜品库存不足: " + dish.getName());
        }
        dish.setStock(dish.getStock() - quantity);
        dish.setSalesCount(dish.getSalesCount() + quantity);
        dishMapper.updateById(dish);
    }

    @Override
    public void restoreStock(Long dishId, int quantity) {
        Dish dish = dishMapper.selectById(dishId);
        if (dish != null) {
            dish.setStock(dish.getStock() + quantity);
            dishMapper.updateById(dish);
        }
    }
}
