package com.campus.delivery.service;

import com.campus.delivery.common.PageResult;
import com.campus.delivery.dto.request.DishQueryRequest;
import com.campus.delivery.entity.Dish;

import java.util.List;

/**
 * 菜品服务
 */
public interface DishService {

    /**
     * 分页查询菜品
     */
    PageResult<Dish> page(DishQueryRequest request);

    /**
     * 按食堂查询上架菜品
     */
    List<Dish> listByCafeteria(Long cafeteriaId);

    /**
     * 详情
     */
    Dish getById(Long id);

    /**
     * 新增/修改菜品 (食堂/管理员)
     */
    Dish saveOrUpdate(Dish dish);

    /**
     * 上下架
     */
    void changeStatus(Long id, Integer status);

    /**
     * 扣减库存
     */
    void reduceStock(Long dishId, int quantity);

    /**
     * 回滚库存
     */
    void restoreStock(Long dishId, int quantity);
}
