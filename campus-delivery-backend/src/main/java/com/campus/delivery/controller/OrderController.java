package com.campus.delivery.controller;

import com.campus.delivery.common.PageResult;
import com.campus.delivery.common.Result;
import com.campus.delivery.dto.request.CreateOrderRequest;
import com.campus.delivery.dto.request.OrderQueryRequest;
import com.campus.delivery.dto.response.OrderVO;
import com.campus.delivery.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "订单管理", description = "订单相关接口")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "学生下单")
    public Result<OrderVO> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return Result.success(orderService.createOrder(request));
    }

    @PostMapping("/{id}/pay")
    @Operation(summary = "支付订单")
    public Result<OrderVO> payOrder(@PathVariable Long id) {
        return Result.success(orderService.payOrder(id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消订单")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return Result.success();
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "食堂确认接单")
    public Result<OrderVO> confirmOrder(@PathVariable Long id) {
        return Result.success(orderService.confirmOrder(id));
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询订单")
    public Result<PageResult<OrderVO>> page(OrderQueryRequest request) {
        return Result.success(orderService.page(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "订单详情")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }

    @GetMapping("/no/{orderNo}")
    @Operation(summary = "按订单号查询")
    public Result<OrderVO> detailByOrderNo(@PathVariable String orderNo) {
        return Result.success(orderService.detailByOrderNo(orderNo));
    }
}
