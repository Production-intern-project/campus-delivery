package com.campus.delivery.service;

import com.campus.delivery.entity.CampusBuilding;
import com.campus.delivery.entity.CampusRoad;

import java.util.List;

/**
 * 校园地理服务
 */
public interface CampusService {

    /**
     * 获取所有建筑
     */
    List<CampusBuilding> listBuildings();

    /**
     * 获取所有道路
     */
    List<CampusRoad> listRoads();

    /**
     * 按类型查询建筑
     */
    List<CampusBuilding> listBuildingsByType(String type);

    /**
     * 建筑详情
     */
    CampusBuilding getBuildingById(Long id);
}
