package com.campus.delivery.dto.response;

import com.campus.delivery.entity.Cabinet;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 自提柜详情 VO (扩展 Cabinet，含关联信息)
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CabinetVO extends Cabinet {

    /** 所属楼栋名称 */
    private String buildingName;

    /** 已占用格口数 */
    private Integer occupiedSlotsCount;
}
