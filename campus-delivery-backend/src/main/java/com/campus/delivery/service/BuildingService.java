package com.campus.delivery.service;

import com.campus.delivery.common.PageResult;
import com.campus.delivery.dto.request.BuildingQueryRequest;
import com.campus.delivery.dto.response.BuildingVO;
import com.campus.delivery.entity.Building;

import java.util.List;
import java.util.Map;

/**
 * 楼栋服务
 */
public interface BuildingService {

    /**
     * 分页查询楼栋
     */
    PageResult<BuildingVO> getBuildingPage(BuildingQueryRequest query);

    /**
     * 按类型获取楼栋列表
     */
    List<Building> getBuildingsByType(String type);

    /**
     * 楼栋详情
     */
    BuildingVO getBuildingDetail(Long id);

    /**
     * 获取楼栋楼层列表
     */
    List<Map<String, Object>> getFloors(Long buildingId);

    /**
     * 新增楼栋
     */
    void saveBuilding(Building building);

    /**
     * 更新楼栋
     */
    void updateBuilding(Building building);

    /**
     * 删除楼栋
     */
    void deleteBuilding(Long id);
}
