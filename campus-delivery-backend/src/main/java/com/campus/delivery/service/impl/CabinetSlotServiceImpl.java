package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.delivery.entity.CabinetSlot;
import com.campus.delivery.exception.BusinessException;
import com.campus.delivery.mapper.CabinetSlotMapper;
import com.campus.delivery.service.CabinetSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 自提柜格口服务实现
 */
@Service
@RequiredArgsConstructor
public class CabinetSlotServiceImpl implements CabinetSlotService {

    private final CabinetSlotMapper cabinetSlotMapper;

    @Override
    public CabinetSlot getById(Long id) {
        return cabinetSlotMapper.selectById(id);
    }

    @Override
    public void save(CabinetSlot slot) {
        cabinetSlotMapper.insert(slot);
    }

    @Override
    public void updateById(CabinetSlot slot) {
        cabinetSlotMapper.updateById(slot);
    }

    @Override
    public void deleteById(Long id) {
        CabinetSlot slot = cabinetSlotMapper.selectById(id);
        if (slot == null) {
            throw new BusinessException("格口不存在");
        }
        cabinetSlotMapper.deleteById(id);
    }

    @Override
    public List<CabinetSlot> listByCabinetId(Long cabinetId) {
        return cabinetSlotMapper.selectList(
                new LambdaQueryWrapper<CabinetSlot>()
                        .eq(CabinetSlot::getCabinetId, cabinetId)
                        .orderByAsc(CabinetSlot::getSlotCode)
        );
    }
}
