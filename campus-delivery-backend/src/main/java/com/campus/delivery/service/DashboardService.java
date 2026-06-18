package com.campus.delivery.service;

import com.campus.delivery.dto.response.DashboardVO;

/**
 * 看板统计服务
 */
public interface DashboardService {

    /**
     * 获取看板统计数据
     */
    DashboardVO getDashboard();
}
