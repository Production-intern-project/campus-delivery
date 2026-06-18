package com.campus.delivery.controller;

import com.campus.delivery.common.Result;
import com.campus.delivery.entity.Cafeteria;
import com.campus.delivery.service.CafeteriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 食堂控制器
 */
@RestController
@RequestMapping("/api/cafeterias")
@RequiredArgsConstructor
@Tag(name = "食堂管理", description = "食堂相关接口")
public class CafeteriaController {

    private final CafeteriaService cafeteriaService;

    @GetMapping
    @Operation(summary = "获取所有食堂")
    public Result<List<Cafeteria>> listAll() {
        return Result.success(cafeteriaService.listAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "食堂详情")
    public Result<Cafeteria> getById(@PathVariable Long id) {
        return Result.success(cafeteriaService.getById(id));
    }
}
