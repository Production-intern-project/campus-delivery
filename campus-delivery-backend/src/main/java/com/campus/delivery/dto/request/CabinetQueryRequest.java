package com.campus.delivery.dto.request;

import lombok.Data;

/**
 * 自提柜查询请求
 */
@Data
public class CabinetQueryRequest {

    /** 柜机名称 (模糊搜索) */
    private String name;

    /** 状态: ONLINE/OFFLINE/MAINTENANCE */
    private String status;

    /** 页码 */
    private Integer current = 1;

    /** 每页大小 */
    private Integer size = 10;
}
