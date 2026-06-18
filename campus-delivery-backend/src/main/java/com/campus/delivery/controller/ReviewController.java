package com.campus.delivery.controller;

import com.campus.delivery.common.Result;
import com.campus.delivery.dto.request.ReviewRequest;
import com.campus.delivery.entity.Review;
import com.campus.delivery.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "评价管理", description = "用户评价相关接口")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @Operation(summary = "提交评价")
    public Result<Review> submit(@Valid @RequestBody ReviewRequest request) {
        return Result.success(reviewService.submit(request));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "按订单查询评价")
    public Result<Review> getByOrderId(@PathVariable Long orderId) {
        return Result.success(reviewService.getByOrderId(orderId));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "按用户查询评价列表")
    public Result<List<Review>> listByUserId(@PathVariable Long userId) {
        return Result.success(reviewService.listByUserId(userId));
    }
}
