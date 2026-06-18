package com.campus.delivery.controller;

import com.campus.delivery.common.PageResult;
import com.campus.delivery.common.Result;
import com.campus.delivery.dto.request.DishQueryRequest;
import com.campus.delivery.entity.Dish;
import com.campus.delivery.service.DishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜品控制器
 */
@RestController
@RequestMapping("/api/dishes")
@RequiredArgsConstructor
@Tag(name = "菜品管理", description = "菜品相关接口")
public class DishController {

    private final DishService dishService;

    @GetMapping("/page")
    @Operation(summary = "分页查询菜品")
    public Result<PageResult<Dish>> page(DishQueryRequest request) {
        return Result.success(dishService.page(request));
    }

    @GetMapping("/cafeteria/{cafeteriaId}")
    @Operation(summary = "按食堂查询上架菜品")
    public Result<List<Dish>> listByCafeteria(@PathVariable Long cafeteriaId) {
        return Result.success(dishService.listByCafeteria(cafeteriaId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "菜品详情")
    public Result<Dish> getById(@PathVariable Long id) {
        return Result.success(dishService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增/修改菜品")
    public Result<Dish> saveOrUpdate(@RequestBody Dish dish) {
        return Result.success(dishService.saveOrUpdate(dish));
    }

    @PostMapping("/{id}/status")
    @Operation(summary = "上下架菜品")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        dishService.changeStatus(id, status);
        return Result.success();
    }
}
