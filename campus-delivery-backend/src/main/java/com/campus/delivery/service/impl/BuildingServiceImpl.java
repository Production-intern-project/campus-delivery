package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.delivery.common.PageResult;
import com.campus.delivery.dto.request.BuildingQueryRequest;
import com.campus.delivery.dto.response.BuildingVO;
import com.campus.delivery.entity.Building;
import com.campus.delivery.entity.Cabinet;
import com.campus.delivery.exception.BusinessException;
import com.campus.delivery.mapper.BuildingMapper;
import com.campus.delivery.mapper.CabinetMapper;
import com.campus.delivery.service.BuildingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 楼栋服务实现
 */
@Service
@RequiredArgsConstructor
public class BuildingServiceImpl implements BuildingService {

    private final BuildingMapper buildingMapper;
    private final CabinetMapper cabinetMapper;

    @Override
    public PageResult<BuildingVO> getBuildingPage(BuildingQueryRequest query) {
        LambdaQueryWrapper<Building> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(query.getName() != null, Building::getName, query.getName())
                .eq(query.getType() != null, Building::getType, query.getType())
                .eq(Building::getStatus, 1)
                .orderByAsc(Building::getCode);
        Page<Building> page = buildingMapper.selectPage(
                new Page<>(query.getCurrent(), query.getSize()), wrapper);
        List<BuildingVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        PageResult<BuildingVO> result = PageResult.empty();
        result.setRecords(voList);
        result.setTotal(page.getTotal());
        result.setSize(page.getSize());
        result.setCurrent(page.getCurrent());
        result.setPages(page.getPages());
        return result;
    }

    @Override
    public List<Building> getBuildingsByType(String type) {
        LambdaQueryWrapper<Building> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(type != null, Building::getType, type)
                .eq(Building::getStatus, 1)
                .orderByAsc(Building::getCode);
        return buildingMapper.selectList(wrapper);
    }

    @Override
    public BuildingVO getBuildingDetail(Long id) {
        Building building = buildingMapper.selectById(id);
        if (building == null) {
            throw new BusinessException("楼栋不存在");
        }
        return convertToVO(building);
    }

    @Override
    public List<Map<String, Object>> getFloors(Long buildingId) {
        Building building = buildingMapper.selectById(buildingId);
        if (building == null) {
            throw new BusinessException("楼栋不存在");
        }
        Integer totalFloors = building.getFloors();
        if (totalFloors == null || totalFloors <= 0) {
            totalFloors = 1;
        }
        List<Map<String, Object>> floors = new ArrayList<>();
        for (int i = 1; i <= totalFloors; i++) {
            Map<String, Object> floor = new HashMap<>();
            floor.put("floor", i);
            floor.put("name", i + "F");
            floors.add(floor);
        }
        return floors;
    }

    @Override
    public void saveBuilding(Building building) {
        buildingMapper.insert(building);
    }

    @Override
    public void updateBuilding(Building building) {
        Building existing = buildingMapper.selectById(building.getId());
        if (existing == null) {
            throw new BusinessException("楼栋不存在");
        }
        buildingMapper.updateById(building);
    }

    @Override
    public void deleteBuilding(Long id) {
        Building building = buildingMapper.selectById(id);
        if (building == null) {
            throw new BusinessException("楼栋不存在");
        }
        buildingMapper.deleteById(id);
    }

    /**
     * 将 Building 转换为 BuildingVO，填充关联信息
     */
    private BuildingVO convertToVO(Building building) {
        BuildingVO vo = new BuildingVO();
        vo.setId(building.getId());
        vo.setName(building.getName());
        vo.setCode(building.getCode());
        vo.setType(building.getType());
        vo.setLatitude(building.getLatitude());
        vo.setLongitude(building.getLongitude());
        vo.setPositionX(building.getPositionX());
        vo.setPositionZ(building.getPositionZ());
        vo.setFloors(building.getFloors());
        vo.setHasCabinet(building.getHasCabinet());
        vo.setHasElevator(building.getHasElevator());
        vo.setCabinetId(building.getCabinetId());
        vo.setDescription(building.getDescription());
        vo.setStatus(building.getStatus());
        vo.setCreateTime(building.getCreateTime());
        vo.setUpdateTime(building.getUpdateTime());
        // 填充自提柜信息
        if (building.getCabinetId() != null) {
            Cabinet cabinet = cabinetMapper.selectById(building.getCabinetId());
            if (cabinet != null) {
                vo.setCabinetName(cabinet.getName());
                vo.setCabinetAvailableSlots(cabinet.getAvailableSlots());
            }
        }
        return vo;
    }
}
