package com.campus.delivery.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 创建订单请求
 */
@Data
public class CreateOrderRequest {

    /** 食堂 ID */
    @NotNull(message = "食堂ID不能为空")
    private Long cafeteriaId;

    /** 订单明细列表 */
    @NotEmpty(message = "订单明细不能为空")
    @Valid
    private List<OrderItemDTO> items;

    /** 送餐地址 */
    private String deliveryAddress;

    /** 送餐纬度 */
    private Double deliveryLatitude;

    /** 送餐经度 */
    private Double deliveryLongitude;

    /** 收件人姓名 */
    private String receiverName;

    /** 收件人电话 */
    private String receiverPhone;

    /** 备注 */
    private String remark;

    /** 支付方式: WECHAT / MOCK */
    private String paymentMethod = "MOCK";

    @Data
    public static class OrderItemDTO {

        @NotNull(message = "菜品ID不能为空")
        private Long dishId;

        @NotNull(message = "数量不能为空")
        private Integer quantity;
    }
}
