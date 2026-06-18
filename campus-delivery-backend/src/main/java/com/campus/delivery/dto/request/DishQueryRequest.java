package com.campus.delivery.dto.request;

import lombok.Data;

/**
 * 菜品查询请求
 */
@Data
public class DishQueryRequest {

    /** 食堂 ID */
    private Long cafeteriaId;

    /** 菜品名称 (模糊搜索) */
    private String name;

    /** 分类 */
    private String category;

    /** 状态: 0 下架 1 上架，null 查全部 */
    private Integer status;

    /** 页码 */
    private Integer current = 1;

    /** 每页大小 */
    private Integer size = 10;
}
