package com.campus.delivery.dto.response;

import com.campus.delivery.entity.Building;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 楼栋详情 VO (扩展 Building，含关联信息)
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BuildingVO extends Building {

    /** 关联的自提柜名称 */
    private String cabinetName;

    /** 自提柜可用格口数 */
    private Integer cabinetAvailableSlots;
}
