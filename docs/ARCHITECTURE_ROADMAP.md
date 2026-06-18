# 校园智能配送系统 · 架构升级与建设路线图

> **版本**: v2.0  
> **日期**: 2026-06-18  
> **状态**: 待评审 (Review Pending)  
> **定位**: 算法研究 + 工程系统 + 展示演示 三者结合，做到最高级架构、最好技术、最完善功能

---

## 一、最终技术架构 (已锁定)

```
┌──────────────────────────────────────────────────────────────────┐
│                            接入层                                 │
│  📱 学生端 uni-app(微信小程序+H5)  🖥️ admin(Vue3+TS)  📺 大屏     │
└───────────┬──────────────────────────┬──────────────────┬────────┘
            │                          │                  │
            └──────── STOMP/SockJS ────┴── HTTP/REST ─────┘
                              │
┌─────────────────────────────┴────────────────────────────────────┐
│                    后端 Spring Boot 3.2 · 模块化单体              │
│  ┌───────────┬───────────┬───────────┬───────────┬─────────────┐ │
│  │   iam/    │  order/   │ delivery/ │ dispatch/ │  campus/    │ │
│  │ 认证授权  │ 点餐闭环  │ 配送取餐  │ 调度算法  │  校园数据    │ │
│  └───────────┴───────────┴───────────┴───────────┴─────────────┘ │
│  monitor/ 统一看板    common/ 跨域工具    infra/ 基础设施         │
└──┬──────────────┬──────────────┬──────────────┬─────────────────┘
   │ MyBatis-Plus │ Caffeine(L1) │  Redisson    │ Micrometer
   ▼              ▼ +Redis(L2)   ▼ 锁/限流/延迟  ▼
┌──────┐    ┌──────────┐    ┌──────────┐    ┌──────────────┐
│MySQL8│    │  Redis 7 │    │  Redis   │    │ Prometheus   │
└──────┘    └──────────┘    └──────────┘    └──────┬───────┘
                                                 ▼
                                          ┌──────────────┐
                                          │   Grafana    │── 嵌入大屏
                                          └──────────────┘
🐳 Docker Compose 一键编排全部基础设施
```

### 技术选型一览

| 层 | 技术 | 版本 | 选型理由 |
|----|------|------|---------|
| 后端框架 | Spring Boot | 3.2.5 | 现状保留,生态成熟 |
| 架构形态 | 模块化单体(DDD) | - | v2并行重构,限界上下文清晰 |
| ORM | MyBatis-Plus | 3.5.6 | 现状保留 |
| 缓存 | Caffeine + Redis 双级 | - | 本地纳秒+分布式共享 |
| 分布式工具 | Redisson | 3.x | 锁/限流/延迟队列,专业可靠 |
| 实时通信 | Spring STOMP + SockJS | - | 声明式订阅/心跳/鉴权 |
| 监控 | Micrometer + Prometheus + Grafana | - | 生产级可观测性 |
| 算法 | KMeans++ + TSP贪心 + 模拟退火 | 自研 | 论文核心 |
| admin | Vue3 + TypeScript(渐进) + Element Plus | 3.5 | 类型安全+统一栈 |
| 大屏 | Vue3 + TS + 百度MapGL + ECharts | - | 真实地图+监控嵌入 |
| 学生端 | uni-app | 3.x | 一套代码多端(微信+H5) |
| 部署 | Docker Compose | - | 一键编排 |

---

## 二、后端模块化 · 6 大限界上下文边界

当前 109 个类平铺在 `controller/service/entity/mapper` 下。v2 按业务领域重组为 6 大限界上下文，新旧并行过渡。

### 目标包结构

```
com.campus.delivery/
│
├── iam/                          【身份与访问管理】
│   ├── controller/   AuthController
│   ├── service/      AuthService
│   ├── entity/       User
│   ├── dto/          LoginRequest/RegisterRequest/LoginResponse
│   └── ...           JwtUtil/JwtInterceptor/UserContext
│
├── order/                        【点餐业务 - 闭环】⭐
│   ├── controller/   OrderController, DishController, CafeteriaController
│   ├── service/      OrderService, DishService, CafeteriaService
│   ├── entity/       Order, OrderItem, Dish, Cafeteria
│   ├── statemachine/ OrderStatus, OrderStateMachine  ⭐新增
│   ├── dto/          CreateOrderRequest, OrderQueryRequest, OrderVO...
│   └── ...           订单全状态机驱动,支付/接单/出餐/取消闭环
│
├── delivery/                     【配送与取餐】
│   ├── controller/   CabinetController, BuildingController, PickupController ⭐新增
│   ├── service/      CabinetService, DeliveryTaskService, PickupService ⭐新增
│   ├── entity/       Cabinet, CabinetSlot, Building, DeliveryTask, DeliveryResource
│   └── dto/          ...
│
├── dispatch/                     【智能调度 + 算法】⭐
│   ├── controller/   DispatchController ⭐新增(当前缺失!)
│   ├── service/      DispatchService, SimulationService, ExperimentService ⭐新增
│   ├── algorithm/
│   │   ├── cluster/    KMeansCluster            ⭐从根移入
│   │   ├── route/      TSPGreedySolver          ⭐从根移入
│   │   ├── optimization/ SimulatedAnnealingOptimizer ⭐从根移入
│   │   ├── allocation/  ResourceAllocator       ⭐新增(从DispatchEngine拆出)
│   │   ├── model/       DispatchOrder/Resource/Result/Route/GeoPoint
│   │   └── DispatchEngine (编排)
│   ├── experiment/   ExperimentRunner ⭐新增(批量算法对比,论文数据)
│   └── dto/          ...
│
├── campus/                       【校园基础数据】
│   ├── controller/   CampusController
│   ├── service/      CampusService
│   ├── entity/       CampusBuilding, CampusRoad
│   └── ...           3D场景数据源(与delivery/building弱关联)
│
├── monitor/                      【监控与统计】
│   ├── controller/   DashboardController
│   ├── service/      DashboardService
│   └── metrics/      自定义业务指标(Micrometer) ⭐新增
│
├── shared/                       【跨域共享】
│   ├── common/       Result/ResultCode/PageResult/CoordinateUtil
│   ├── config/       所有@Configuration (Cors/Redis/Cache/WebSocket/Mybatis...)
│   ├── exception/    BusinessException/GlobalExceptionHandler
│   └── constants/    DeliveryConstants(拆分到各域后剩余的全局常量)
│
└── CampusDeliveryApplication.java
```

### v2 并行过渡策略

1. **新建 v2 包结构**，新代码直接写在域包内
2. **老代码标记 `@Deprecated`**，逐步迁移（先迁无依赖的 entity/dto，再迁 service/controller）
3. **新旧 API 共存**：老 `/api/orders` 和新 `/api/v2/orders` 一段时间内都能用，前端逐步切换
4. **全部迁移完成后删除老包**，做一次最终整理提交

### 迁移优先级（从无依赖到高依赖）

| 批次 | 内容 | 依赖 | 风险 |
|------|------|------|------|
| M1 | 共享层 shared/(common/config/exception/constants) | 无 | 低 |
| M2 | iam/ 域 | shared | 低 |
| M3 | campus/ 域 | shared | 低 |
| M4 | dispatch/ 域(含算法子包归位) | shared | 中(算法核心) |
| M5 | delivery/ 域 | shared, dispatch | 中 |
| M6 | order/ 域 + 状态机 | shared, delivery | 高(改动最多) |
| M7 | monitor/ 域 | 全部 | 低(最后) |

---

## 三、三阶段执行计划

### 🏗️ 阶段一: 地基建设 (必须先做)

后端是所有端的依赖，基建必须先到位。本阶段产出：模块化骨架 + 业务闭环 + STOMP + Redisson。

#### 步骤 1.1 — 共享层与 v2 骨架搭建
**目标**: 建立新包结构，迁入无依赖的共享代码
**改动文件**:
- 新建 `shared/common/`、`shared/config/`、`shared/exception/`、`shared/constants/`
- 迁移: `common/*` → `shared/common/`、`config/*` → `shared/config/`、`exception/*` → `shared/exception/`
- 老包标记 `@Deprecated`
**验证**: `mvn compile` 通过，应用正常启动

#### 步骤 1.2 — iam/campus 域迁移
**目标**: 迁入低依赖域
**改动文件**: iam/(User+Auth相关), campus/(CampusBuilding+Road相关) 的 controller/service/entity/mapper/dto
**验证**: `/api/auth/login`、`/api/campus/buildings` 正常工作

#### 步骤 1.3 — dispatch 域 + 算法子包归位
**目标**: 调度域建立，算法类归入子包，**补齐缺失的 DispatchController**
**改动文件**:
- 迁移 DispatchService/SimulationService → dispatch/service/
- KMeansCluster → dispatch/algorithm/cluster/
- TSPGreedySolver → dispatch/algorithm/route/
- SimulatedAnnealingOptimizer → dispatch/algorithm/optimization/
- DispatchEngine 拆分: 编排部分保留,资源分配拆出 allocation/ResourceAllocator
- ⭐**新建 DispatchController** 暴露 HTTP 接口(当前完全缺失!)
**验证**: `/api/dispatch/run`、`/api/dispatch/compare` 可调用

#### 步骤 1.4 — delivery 域迁移
**目标**: 配送域建立(含自提柜/楼栋/取餐)
**改动文件**: Cabinet/Building/DeliveryTask/DeliveryResource 相关全套迁移
**验证**: 自提柜格口分配、楼栋查询正常

#### 步骤 1.5 — order 域 + 状态机 + 业务闭环 ⭐核心
**目标**: 点餐业务闭环，订单状态机统一驱动
**改动文件**:
- 迁移 Order/OrderItem/Dish/Cafeteria 全套
- ⭐**新建 order/statemachine/OrderStatus 枚举 + OrderStateMachine**
- 修复: `updateStatus` 接入状态机(禁止乱改)
- 修复: 库存原子扣减(乐观锁 version)
- 修复: createOrder 消除二次循环 getById
- 修复: toOrderVO/page 批量查询治 N+1
- ⭐**新增**: 食堂接单队列、取餐码验证流程
**验证**: 完整跑通"下单→支付→接单→出餐→调度→配送→取餐→评价"

#### 步骤 1.6 — STOMP 实时通信升级
**目标**: 原生 WebSocket → STOMP，加鉴权/心跳
**改动文件**:
- pom.xml 加 spring-messaging(已在boot内)
- 重写 WebSocketConfig → STOMP endpoint `/ws` + message broker
- 重写 DeliveryWebSocketHandler → STOMP 的 ApplicationEventListener/CrudRepository 模式
- ⭐新建共享订阅 topic: `/topic/resources`(位置)、`/topic/orders/{id}`(状态)、`/topic/dispatch`(进度)
- 加 HandshakeInterceptor 校验 JWT
- 前端 admin/frontend: `@stomp/stompjs` 替换原生 wsClient
**验证**: 前端实时收到位置推送，断线重连，未授权连接被拒

#### 步骤 1.7 — Redisson 集成 + 二级缓存做实
**目标**: 分布式工具落地，缓存真正用起来
**改动文件**:
- pom.xml 加 redisson-spring-boot-starter
- 新建 RedissonConfig
- 库存扣减用 RedissonLock 包裹
- 接口限流: 自定义 @RateLimiter 注解 + Redisson 令牌桶
- 延迟队列: 自提柜 90 分钟自动释放格口
- 菜品/食堂/楼栋/建筑/自提柜 加 @Cacheable(Caffeine L1)
- Redis 做 JWT 黑名单(登出失效) + L2 缓存
**验证**: 并发下单不超卖，登出后 token 失效，热点查询命中缓存

#### 步骤 1.8 — 数据库索引 + 配置环境分离
**改动文件**:
- 新建 sql/05_indexes.sql(给 order/delivery_task/dish/cabinet_slot 建索引)
- 拆 application.yml → application.yml(公共) + application-dev.yml + application-prod.yml
- 密码/密钥改 `${DB_PASSWORD:root123}` 占位
- prod 关闭 SQL 日志
**验证**: 分页查询走索引，prod 配置无明文敏感信息

---

### 🚀 阶段二: 多板块并行 (阶段一完成后)

三路并行推进，避免单线程卡顿。

#### 路 A — 算法深化与实验 (dispatch 域延伸)
- A1: 无人机订单分离聚类(空中直线 vs 地面 path 距离)
- A2: TSP 加 pickup-before-delivery 约束(取餐后才能送)
- A3: 自提柜约束(配送到柜优先就近柜 + 格口预占)
- A4: 电量/载重阈值抽到配置
- A5: ⭐**ExperimentRunner 实验框架**(批量订单规模下 贪心vsSA 对比)
- A6: 修复 SA 的 `{:.1f}` 日志 bug + 算法随机种子可配置
- A7: ⭐**算法单元测试**(JUnit5,KMeans/TSP/SA 正确性固化)

#### 路 B — 学生端 uni-app (新建 campus-delivery-mp)
- B1: uni-app 项目脚手架 + 全局样式(白嫖爽提 wxss)
- B2: 首页(食堂列表/推荐)
- B3: 店铺详情(菜品分类+加购,爽提 shop.wxml 参考)
- B4: 购物车/结算(地址+用餐方式+下单)
- B5: 订单列表 + 订单详情
- B6: ⭐取餐码页面(显示/扫码取餐)
- B7: 我的(个人中心)
- B8: uni-app 请求封装(对接后端,带 JWT)

#### 路 C — admin TS 化 + 大屏打磨
- C1: admin 配置 TypeScript 支持(tsconfig + vite)
- C2: 新页面/重构页面用 `<script setup lang="ts">`
- C3: admin Scene3D 弱化为"资源分布图"(别和大屏画一样轨迹)
- C4: 大屏加算法对比可视化(ECharts 雷达图/收敛曲线)
- C5: 百度地图 AK 移到环境变量(.env)

---

### 🎯 阶段三: 收尾与增强

#### 步骤 3.1 — Prometheus + Grafana 监控
- docker-compose 加 prometheus + grafana 服务
- 后端加 micrometer-registry-prometheus + 暴露 actuator 指标
- 自定义业务指标(调度次数、订单量、缓存命中率)
- Grafana 导入 JVM/MySQL 仪表盘模板
- ⭐大屏嵌入 Grafana 监控面板

#### 步骤 3.2 — 文档与工程
- docs/ 补充: 架构说明、部署手册、API 文档(Knife4j 完善 @Operation/@Schema)
- README 重写(一键启动 + 架构图 + 截图)
- .gitignore 清理(排除 wechat_devtools_setup.exe、shuangti-decompile 二进制)
- 全局参数校验(@Valid + 分组校验)

#### 步骤 3.3 — 联调与压测
- 三端(小程序/admin/大屏) 联调完整业务流
- 压测(JMeter/wrk) 验证缓存/限流/锁效果
- Grafana 记录压测数据(论文素材)

---

## 四、关键设计决策记录

| 日期 | 决策 | 理由 |
|------|------|------|
| 2026-06-18 | 模块化单体(非微服务) | 校园系统量级,单体简单+清晰边界,避免过度设计 |
| 2026-06-18 | uni-app 多端(非原生) | 一套代码微信+H5,多端是加分项 |
| 2026-06-18 | STOMP 升级(非修补原生WS) | Spring 推荐方案,声明式订阅更专业 |
| 2026-06-18 | v2 并行重构(非一次性/非渐进) | 新旧共存降低风险,过渡期可开发 |
| 2026-06-18 | 加 Redisson + Prometheus | 两项独立增益,配合缓存/大屏,性价比最高 |
| 2026-06-18 | 不加 OR-Tools/CI | 暂不纳入(依赖实验框架/测试先行),后续可追加 |
| 2026-06-18 | admin 渐进式 TS | 不全量迁移,新页面用 TS 趋势统一 |

---

## 五、验收标准

每个步骤完成的判定标准:
1. **可编译**: `mvn clean compile` 无错误
2. **可启动**: 应用正常启动,无 Bean 冲突
3. **功能不回归**: 原有 API 行为不变(自动化测试或手工验证)
4. **新功能可用**: 新增接口/特性按预期工作
5. **代码规范**: 符合现有代码风格(注释密度、命名、分层)

---

## 六、风险与对策

| 风险 | 概率 | 对策 |
|------|------|------|
| 模块化重构破坏现有功能 | 中 | v2 并行,老 API 保留直到新 API 验证通过 |
| STOMP 迁移导致前端实时失效 | 中 | 保留原生 WS 端点过渡,双写推送 |
| uni-app 白嫖爽提样式成本高 | 中 | 优先白嫖 wxss(样式),wxml 作参考重写 |
| 工作量超预期 | 高 | 严格按阶段推进,每阶段可独立交付 |

---

*本路线图为后续所有开发的纲领。任何架构偏离需更新此文档并重新评审。*
