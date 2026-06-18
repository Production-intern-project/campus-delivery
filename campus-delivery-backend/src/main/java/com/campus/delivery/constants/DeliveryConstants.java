package com.campus.delivery.constants;

/**
 * 配送系统常量
 */
public final class DeliveryConstants {

    private DeliveryConstants() {}

    /* ============ 用户角色 ============ */
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CANTEEN = "CANTEEN";

    /* ============ 订单状态 ============ */
    public static final String ORDER_PENDING = "PENDING";
    public static final String ORDER_PAID = "PAID";
    public static final String ORDER_CONFIRMED = "CONFIRMED";
    public static final String ORDER_PREPARING = "PREPARING";
    public static final String ORDER_DISPATCHED = "DISPATCHED";
    public static final String ORDER_IN_TRANSIT = "IN_TRANSIT";
    public static final String ORDER_DELIVERED = "DELIVERED";
    public static final String ORDER_COMPLETED = "COMPLETED";
    public static final String ORDER_CANCELLED = "CANCELLED";

    /** 订单状态中文描述 */
    public static String orderStatusText(String status) {
        if (status == null) return "未知";
        return switch (status) {
            case ORDER_PENDING -> "待支付";
            case ORDER_PAID -> "已支付";
            case ORDER_CONFIRMED -> "已确认";
            case ORDER_PREPARING -> "制作中";
            case ORDER_DISPATCHED -> "已调度";
            case ORDER_IN_TRANSIT -> "配送中";
            case ORDER_DELIVERED -> "已送达";
            case ORDER_COMPLETED -> "已完成";
            case ORDER_CANCELLED -> "已取消";
            default -> status;
        };
    }

    /* ============ 配送资源 ============ */
    public static final String RESOURCE_ROBOT = "ROBOT";
    public static final String RESOURCE_CAR = "CAR";
    public static final String RESOURCE_DRONE = "DRONE";

    public static final String RESOURCE_IDLE = "IDLE";
    public static final String RESOURCE_BUSY = "BUSY";
    public static final String RESOURCE_CHARGING = "CHARGING";
    public static final String RESOURCE_MAINTENANCE = "MAINTENANCE";
    public static final String RESOURCE_OFFLINE = "OFFLINE";

    public static String resourceTypeText(String type) {
        if (type == null) return "未知";
        return switch (type) {
            case RESOURCE_ROBOT -> "配送机器人";
            case RESOURCE_CAR -> "无人车";
            case RESOURCE_DRONE -> "无人机";
            default -> type;
        };
    }

    public static String resourceStatusText(String status) {
        if (status == null) return "未知";
        return switch (status) {
            case RESOURCE_IDLE -> "空闲";
            case RESOURCE_BUSY -> "配送中";
            case RESOURCE_CHARGING -> "充电中";
            case RESOURCE_MAINTENANCE -> "维护中";
            case RESOURCE_OFFLINE -> "离线";
            default -> status;
        };
    }

    /* ============ 配送任务状态 ============ */
    public static final String TASK_PENDING = "PENDING";
    public static final String TASK_ASSIGNED = "ASSIGNED";
    public static final String TASK_PICKING_UP = "PICKING_UP";
    public static final String TASK_IN_TRANSIT = "IN_TRANSIT";
    public static final String TASK_ARRIVED = "ARRIVED";
    public static final String TASK_COMPLETED = "COMPLETED";
    public static final String TASK_FAILED = "FAILED";

    /* ============ 默认配送费 ============ */
    public static final java.math.BigDecimal DEFAULT_DELIVERY_FEE =
            new java.math.BigDecimal("2.00");

    /* ============ Redis 缓存 Key ============ */
    public static final String CACHE_BUILDINGS = "campus:buildings";
    public static final String CACHE_ROADS = "campus:roads";
    public static final String CACHE_DISHES = "campus:dishes";
    public static final String CACHE_CAFETERIAS = "campus:cafeterias";
    public static final String CACHE_DASHBOARD = "campus:dashboard";

    /** WebSocket 主题 */
    public static final String TOPIC_RESOURCE_LOCATION = "topic.resource.location";
    public static final String TOPIC_ORDER_STATUS = "topic.order.status";
    public static final String TOPIC_DISPATCH_RESULT = "topic.dispatch.result";
}
