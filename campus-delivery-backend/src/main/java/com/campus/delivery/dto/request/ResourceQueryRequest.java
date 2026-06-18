package com.campus.delivery.dto.request;

import lombok.Data;

/**
 * 配送资源查询请求
 */
@Data
public class ResourceQueryRequest {

    /** 资源类型: ROBOT/CAR/DRONE */
    private String type;

    /** 资源状态: IDLE/BUSY/CHARGING/MAINTENANCE/OFFLINE */
    private String status;

    /** 页码 */
    private Integer current = 1;

    /** 每页大小 */
    private Integer size = 10;
}
