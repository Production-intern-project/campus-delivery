package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.delivery.entity.CampusBuilding;
import com.campus.delivery.entity.CampusRoad;
import com.campus.delivery.mapper.CampusBuildingMapper;
import com.campus.delivery.mapper.CampusRoadMapper;
import com.campus.delivery.service.CampusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 校园地理服务实现
 */
@Service
@RequiredArgsConstructor
public class CampusServiceImpl implements CampusService {

    private final CampusBuildingMapper campusBuildingMapper;
    private final CampusRoadMapper campusRoadMapper;

    @Override
    public List<CampusBuilding> listBuildings() {
        return campusBuildingMapper.selectList(
                new LambdaQueryWrapper<CampusBuilding>().orderByAsc(CampusBuilding::getId));
    }

    @Override
    public List<CampusRoad> listRoads() {
        return campusRoadMapper.selectList(
                new LambdaQueryWrapper<CampusRoad>().orderByAsc(CampusRoad::getId));
    }

    @Override
    public List<CampusBuilding> listBuildingsByType(String type) {
        return campusBuildingMapper.selectList(
                new LambdaQueryWrapper<CampusBuilding>()
                        .eq(CampusBuilding::getType, type)
                        .orderByAsc(CampusBuilding::getId));
    }

    @Override
    public CampusBuilding getBuildingById(Long id) {
        return campusBuildingMapper.selectById(id);
    }
}
