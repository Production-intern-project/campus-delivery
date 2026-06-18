package com.campus.delivery.service;

import com.campus.delivery.common.PageResult;
import com.campus.delivery.dto.request.CabinetQueryRequest;
import com.campus.delivery.dto.response.CabinetVO;
import com.campus.delivery.entity.Cabinet;
import com.campus.delivery.entity.CabinetSlot;

import java.util.List;

/**
 * 自提柜服务
 */
public interface CabinetService {

    /**
     * 分页查询自提柜
     */
    PageResult<CabinetVO> getCabinetPage(CabinetQueryRequest query);

    /**
     * 获取全部自提柜列表
     */
    List<Cabinet> getAllCabinets();

    /**
     * 自提柜详情
     */
    CabinetVO getCabinetDetail(Long id);

    /**
     * 新增自提柜
     */
    void saveCabinet(Cabinet cabinet);

    /**
     * 更新自提柜
     */
    void updateCabinet(Cabinet cabinet);

    /**
     * 删除自提柜
     */
    void deleteCabinet(Long id);

    /**
     * 切换自提柜状态 (上线/下线/维护)
     */
    void toggleStatus(Long id, String status);

    /**
     * 分配格口 (为订单分配一个空闲格口)
     */
    CabinetSlot assignSlot(Long cabinetId, Long orderId);

    /**
     * 远程开箱取餐
     */
    void openSlot(Long slotId);

    /**
     * 根据柜机 ID 获取格口列表
     */
    List<CabinetSlot> getSlotsByCabinetId(Long cabinetId);
}
