package com.campus.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 调度记录 (用于多算法对比分析、毕设核心数据)
 */
@Data
@TableName("dispatch_record")
public class DispatchRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 批次号 (同一次调度的所有订单共享) */
    private String batchNo;

    /** 算法名称: KMEANS_TSP_GREEDY / KMEANS_TSP_SA / GENETIC / NEAREST_NEIGHBOR */
    private String algorithm;

    /** 订单数量 */
    private Integer ordersCount;

    /** 投入资源数量 */
    private Integer resourcesUsed;

    /** 总配送距离 (米) */
    private Integer totalDistance;

    /** 总耗时 (秒) */
    private Integer totalTime;

    /** 算法计算耗时 (毫秒) */
    private Long computationTimeMs;

    /** 优化评分 0-100 */
    private BigDecimal optimizationScore;

    /** 资源利用率 0-100% */
    private BigDecimal resourceUtilization;

    /** 平均配送距离 (米) */
    private BigDecimal avgDistance;

    /** 调度详情 (JSON) */
    private String dispatchDetail;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createTime;
}
