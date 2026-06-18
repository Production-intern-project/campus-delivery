package com.campus.delivery.service;

import com.campus.delivery.entity.CabinetSlot;

import java.util.List;

/**
 * 自提柜格口服务
 */
public interface CabinetSlotService {

    /**
     * 根据 ID 查询格口
     */
    CabinetSlot getById(Long id);

    /**
     * 新增格口
     */
    void save(CabinetSlot slot);

    /**
     * 更新格口
     */
    void updateById(CabinetSlot slot);

    /**
     * 删除格口
     */
    void deleteById(Long id);

    /**
     * 根据柜机 ID 获取所有格口
     */
    List<CabinetSlot> listByCabinetId(Long cabinetId);
}
