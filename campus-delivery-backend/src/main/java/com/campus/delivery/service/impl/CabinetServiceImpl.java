package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.delivery.common.PageResult;
import com.campus.delivery.dto.request.CabinetQueryRequest;
import com.campus.delivery.dto.response.CabinetVO;
import com.campus.delivery.entity.Cabinet;
import com.campus.delivery.entity.CabinetSlot;
import com.campus.delivery.entity.Building;
import com.campus.delivery.exception.BusinessException;
import com.campus.delivery.mapper.CabinetMapper;
import com.campus.delivery.mapper.CabinetSlotMapper;
import com.campus.delivery.mapper.BuildingMapper;
import com.campus.delivery.service.CabinetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 自提柜服务实现
 */
@Service
@RequiredArgsConstructor
public class CabinetServiceImpl implements CabinetService {

    private final CabinetMapper cabinetMapper;
    private final CabinetSlotMapper cabinetSlotMapper;
    private final BuildingMapper buildingMapper;

    @Override
    public PageResult<CabinetVO> getCabinetPage(CabinetQueryRequest query) {
        LambdaQueryWrapper<Cabinet> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(query.getName() != null, Cabinet::getName, query.getName())
                .eq(query.getStatus() != null, Cabinet::getStatus, query.getStatus())
                .orderByDesc(Cabinet::getCreateTime);
        Page<Cabinet> page = cabinetMapper.selectPage(
                new Page<>(query.getCurrent(), query.getSize()), wrapper);
        // 转换为 VO，填充关联信息
        List<CabinetVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        PageResult<CabinetVO> result = PageResult.empty();
        result.setRecords(voList);
        result.setTotal(page.getTotal());
        result.setSize(page.getSize());
        result.setCurrent(page.getCurrent());
        result.setPages(page.getPages());
        return result;
    }

    @Override
    public List<Cabinet> getAllCabinets() {
        return cabinetMapper.selectList(null);
    }

    @Override
    public CabinetVO getCabinetDetail(Long id) {
        Cabinet cabinet = cabinetMapper.selectById(id);
        if (cabinet == null) {
            throw new BusinessException("自提柜不存在");
        }
        return convertToVO(cabinet);
    }

    @Override
    public void saveCabinet(Cabinet cabinet) {
        if (cabinet.getTotalSlots() != null && cabinet.getAvailableSlots() == null) {
            cabinet.setAvailableSlots(cabinet.getTotalSlots());
        }
        cabinetMapper.insert(cabinet);
    }

    @Override
    public void updateCabinet(Cabinet cabinet) {
        Cabinet existing = cabinetMapper.selectById(cabinet.getId());
        if (existing == null) {
            throw new BusinessException("自提柜不存在");
        }
        cabinetMapper.updateById(cabinet);
    }

    @Override
    public void deleteCabinet(Long id) {
        Cabinet cabinet = cabinetMapper.selectById(id);
        if (cabinet == null) {
            throw new BusinessException("自提柜不存在");
        }
        // 检查是否有已占用格口
        Long occupiedCount = cabinetSlotMapper.selectCount(
                new LambdaQueryWrapper<CabinetSlot>()
                        .eq(CabinetSlot::getCabinetId, id)
                        .eq(CabinetSlot::getStatus, "OCCUPIED")
        );
        if (occupiedCount > 0) {
            throw new BusinessException("该自提柜存在已占用格口，无法删除");
        }
        // 先删除格口记录
        cabinetSlotMapper.delete(new LambdaQueryWrapper<CabinetSlot>()
                .eq(CabinetSlot::getCabinetId, id));
        cabinetMapper.deleteById(id);
    }

    @Override
    public void toggleStatus(Long id, String status) {
        Cabinet cabinet = cabinetMapper.selectById(id);
        if (cabinet == null) {
            throw new BusinessException("自提柜不存在");
        }
        cabinet.setStatus(status);
        cabinetMapper.updateById(cabinet);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CabinetSlot assignSlot(Long cabinetId, Long orderId) {
        Cabinet cabinet = cabinetMapper.selectById(cabinetId);
        if (cabinet == null) {
            throw new BusinessException("自提柜不存在");
        }
        if (!"ONLINE".equals(cabinet.getStatus())) {
            throw new BusinessException("自提柜当前不在线，无法分配格口");
        }
        // 查找第一个空闲格口
        CabinetSlot slot = cabinetSlotMapper.selectOne(
                new LambdaQueryWrapper<CabinetSlot>()
                        .eq(CabinetSlot::getCabinetId, cabinetId)
                        .eq(CabinetSlot::getStatus, "EMPTY")
                        .orderByAsc(CabinetSlot::getId)
                        .last("LIMIT 1")
        );
        if (slot == null) {
            throw new BusinessException("自提柜暂无空闲格口");
        }
        // 更新格口状态
        slot.setStatus("OCCUPIED");
        slot.setOrderId(orderId);
        slot.setPickupCode(generatePickupCode());
        slot.setExpireTime(LocalDateTime.now().plusHours(24));
        cabinetSlotMapper.updateById(slot);
        // 更新可用格口数
        if (cabinet.getAvailableSlots() != null && cabinet.getAvailableSlots() > 0) {
            cabinet.setAvailableSlots(cabinet.getAvailableSlots() - 1);
            cabinetMapper.updateById(cabinet);
        }
        return slot;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void openSlot(Long slotId) {
        CabinetSlot slot = cabinetSlotMapper.selectById(slotId);
        if (slot == null) {
            throw new BusinessException("格口不存在");
        }
        if (!"OCCUPIED".equals(slot.getStatus())) {
            throw new BusinessException("当前格口状态不允许开箱取餐");
        }
        // 更新格口为空闲
        slot.setStatus("EMPTY");
        slot.setOpenTime(LocalDateTime.now());
        slot.setOrderId(null);
        slot.setPickupCode(null);
        slot.setExpireTime(null);
        cabinetSlotMapper.updateById(slot);
        // 更新柜机可用格口数
        Cabinet cabinet = cabinetMapper.selectById(slot.getCabinetId());
        if (cabinet != null && cabinet.getAvailableSlots() != null) {
            cabinet.setAvailableSlots(cabinet.getAvailableSlots() + 1);
            cabinetMapper.updateById(cabinet);
        }
    }

    @Override
    public List<CabinetSlot> getSlotsByCabinetId(Long cabinetId) {
        return cabinetSlotMapper.selectList(
                new LambdaQueryWrapper<CabinetSlot>()
                        .eq(CabinetSlot::getCabinetId, cabinetId)
                        .orderByAsc(CabinetSlot::getSlotCode)
        );
    }

    /**
     * 将 Cabinet 转换为 CabinetVO，填充关联信息
     */
    private CabinetVO convertToVO(Cabinet cabinet) {
        CabinetVO vo = new CabinetVO();
        vo.setId(cabinet.getId());
        vo.setName(cabinet.getName());
        vo.setCode(cabinet.getCode());
        vo.setLocation(cabinet.getLocation());
        vo.setLatitude(cabinet.getLatitude());
        vo.setLongitude(cabinet.getLongitude());
        vo.setPositionX(cabinet.getPositionX());
        vo.setPositionZ(cabinet.getPositionZ());
        vo.setTotalSlots(cabinet.getTotalSlots());
        vo.setAvailableSlots(cabinet.getAvailableSlots());
        vo.setStatus(cabinet.getStatus());
        vo.setHasDisinfection(cabinet.getHasDisinfection());
        vo.setHasHeating(cabinet.getHasHeating());
        vo.setBuildingId(cabinet.getBuildingId());
        vo.setCreateTime(cabinet.getCreateTime());
        vo.setUpdateTime(cabinet.getUpdateTime());
        // 填充楼栋名称
        if (cabinet.getBuildingId() != null) {
            Building building = buildingMapper.selectById(cabinet.getBuildingId());
            if (building != null) {
                vo.setBuildingName(building.getName());
            }
        }
        // 统计已占用格口数
        if (cabinet.getId() != null) {
            Long occupiedCount = cabinetSlotMapper.selectCount(
                    new LambdaQueryWrapper<CabinetSlot>()
                            .eq(CabinetSlot::getCabinetId, cabinet.getId())
                            .eq(CabinetSlot::getStatus, "OCCUPIED")
            );
            vo.setOccupiedSlotsCount(occupiedCount.intValue());
        } else {
            vo.setOccupiedSlotsCount(0);
        }
        return vo;
    }

    /**
     * 生成6位数字取件码
     */
    private String generatePickupCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}
