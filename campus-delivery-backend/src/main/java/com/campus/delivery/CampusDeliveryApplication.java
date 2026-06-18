package com.campus.delivery;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 校园智能配送系统启动类
 * <p>
 * 西安石油大学鄠邑校区智能配送系统
 * - 智能调度引擎（K-Means + TSP + 模拟退火）
 * - 多种配送方式（机器人 / 无人车 / 无人机）
 * - 3D 可视化展示
 * - WebSocket 实时推送
 *
 * @author campus-delivery
 */
@SpringBootApplication
@MapperScan("com.campus.delivery.mapper")
@EnableScheduling   // 开启定时任务（位置推送、对账等）
@EnableAsync        // 开启异步任务（算法计算、推送）
@EnableCaching      // 开启缓存（Redis + Caffeine）
public class CampusDeliveryApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusDeliveryApplication.class, args);
        System.out.println("""

                ╔══════════════════════════════════════════════════════════╗
                ║                                                          ║
                ║    校园智能配送系统启动成功!                              ║
                ║    Campus Smart Delivery System                          ║
                ║    西安石油大学鄠邑校区                                  ║
                ║                                                          ║
                ║    API文档: http://localhost:8080/doc.html               ║
                ║                                                          ║
                ╚══════════════════════════════════════════════════════════╝
                """);
    }
}
