package com.campus.delivery.dto.request;

import lombok.Data;

/**
 * 楼栋查询请求
 */
@Data
public class BuildingQueryRequest {

    /** 楼栋名称 (模糊搜索) */
    private String name;

    /** 类型: DORMITORY/TEACHING/LAB */
    private String type;

    /** 页码 */
    private Integer current = 1;

    /** 每页大小 */
    private Integer size = 10;
}
