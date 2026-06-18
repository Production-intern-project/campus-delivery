package com.campus.delivery.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情响应 (含订单明细)
 */
@Data
public class OrderVO {

    private Long id;
    private String orderNo;
    private Long userId;
    private String username;
    private Long cafeteriaId;
    private String cafeteriaName;
    private BigDecimal totalAmount;
    private BigDecimal deliveryFee;
    private String status;
    private String statusText;

    private String deliveryAddress;
    private Double deliveryLatitude;
    private Double deliveryLongitude;
    private String receiverName;
    private String receiverPhone;
    private String remark;

    private String paymentMethod;
    private LocalDateTime paymentTime;
    private LocalDateTime estimatedDeliveryTime;
    private LocalDateTime actualDeliveryTime;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 订单明细 */
    private List<OrderItemVO> items;

    /** 配送任务信息 (如有) */
    private DeliveryTaskVO task;

    @Data
    public static class OrderItemVO {
        private Long id;
        private Long dishId;
        private String dishName;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
    }

    @Data
    public static class DeliveryTaskVO {
        private Long id;
        private Long resourceId;
        private String resourceName;
        private String resourceType;
        private String status;
        private Integer distanceMeters;
        private Integer estimatedTime;
        private String algorithmUsed;
    }
}
