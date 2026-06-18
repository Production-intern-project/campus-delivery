package com.campus.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.delivery.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /** 按状态统计订单数 */
    @Select("SELECT status, COUNT(*) AS cnt FROM `order` " +
            "WHERE create_time >= #{start} GROUP BY status")
    List<Map<String, Object>> countByStatus(@Param("start") LocalDateTime start);

    /** 按小时统计下单量 (当日) */
    @Select("SELECT HOUR(create_time) AS hour, COUNT(*) AS cnt FROM `order` " +
            "WHERE DATE(create_time) = CURDATE() GROUP BY HOUR(create_time) ORDER BY hour")
    List<Map<String, Object>> countByHourToday();
}
