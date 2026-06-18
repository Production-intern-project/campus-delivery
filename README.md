# 🍱 校园智能配送系统

> 基于爽提云餐厅业务模式，为**西安石油大学鄠邑校区**打造的校园智能配送系统  
> **在线点餐 → 食堂出餐 → 智能调度(机器人/无人车/无人机) → 自提柜取餐**

## 📌 项目定位

- **核心算法**: K-Means++ 聚类 + TSP 贪心路径规划 + 模拟退火优化
- **多端覆盖**: 管理后台(Vue3) + 可视化大屏(百度MapGL) + 学生端小程序(uni-app)
- **技术栈**: Spring Boot 3.2 模块化单体 + MyBatis-Plus + Redis + WebSocket(STOMP)

---

## 📂 项目结构

```
校园智能配送系统/
├── campus-delivery-backend/     # 后端 (Spring Boot 3.2.5)
│   └── src/main/java/com/campus/delivery/
│       ├── algorithm/            # 调度算法 (K-Means/TSP/SA)
│       ├── common/              # 工具类
│       ├── config/              # 配置
│       ├── constants/            # 常量
│       ├── controller/           # 控制器 (10个)
│       ├── dto/                  # 数据传输对象
│       ├── entity/               # 实体 (14个)
│       ├── exception/            # 异常处理
│       ├── interceptor/          # JWT拦截器
│       ├── mapper/               # MyBatis-Plus Mapper (15个)
│       ├── service/              # 业务接口+实现 (15个)
│       └── websocket/            # WebSocket处理器
├── campus-delivery-admin/       # 管理后台前端 (Vue3 + Element Plus)
│   └── src/views/                # 12个页面
├── campus-delivery-frontend/    # 可视化大屏 (Vue3 + TS + 百度MapGL)
├── campus-delivery-mp/          # 学生端小程序 (uni-app, 待开发)
├── sql/                          # 数据库脚本 (MySQL 8.0)
├── scripts/                      # 工具脚本
├── docs/                         # 项目文档
│   └── ARCHITECTURE_ROADMAP.md   # 🔑 架构升级路线图(必读!)
├── docker-compose.yml            # Docker编排 (MySQL + Redis)
├── .env.example                  # 环境变量模板(复制为.env填实际值)
└── 开发手册.md                   # 开发手册(持续更新)
```

---

## 🚀 一键启动

### 前置条件

- JDK 17+
- Node.js 18+
- Docker & Docker Compose
- 微信开发者工具(开发小程序时)

### 1. 克隆仓库

```bash
git clone https://github.com/Production-intern-project/-.git
cd -
```

### 2. 配置环境变量

```bash
cp .env.example .env
# 编辑 .env 填入实际值(数据库密码等)
```

### 3. 启动基础设施 (MySQL + Redis)

```bash
docker-compose up -d
```

等待 MySQL/Redis 就绪（约 10 秒，Docker 会自动执行 SQL 初始化）。

### 4. 启动后端

```bash
cd campus-delivery-backend
mvn spring-boot:run
# 后端运行在 http://localhost:8080
# API文档: http://localhost:8080/doc.html
```

### 5. 启动管理后台

```bash
cd campus-delivery-admin
npm install
npm run dev
# 运行在 http://localhost:3000
```

### 6. 启动可视化大屏

```bash
cd campus-delivery-frontend
npm install
npm run dev
# 运行在 http://localhost:5173
```

### 7. 学生端小程序 (待开发)

```bash
cd campus-delivery-mp
# 使用 HBuilderX 打开, 运行到微信小程序模拟器或浏览器
```

---

## 🔑 架构路线图

**[docs/ARCHITECTURE_ROADMAP.md](docs/ARCHITECTURE_ROADMAP.md)** 是项目的**架构升级纲领文档**，包含：

- 最终技术架构图（已锁定）
- 后端 6 大限界上下文划分
- v2 并行重构策略
- 三阶段执行计划（含每步文件清单 + 验证点）
- 技术选型理由

**所有小组成员必须先阅读此文档再开始开发。**

---

## 🛠 技术栈

| 层 | 技术 | 版本 |
|----|------|------|
| 后端 | Spring Boot + MyBatis-Plus + MySQL + Redis | 3.2.5 / 3.5.6 / 8.0 / 7 |
| 算法 | K-Means++ + TSP贪心 + 模拟退火 | 自研 |
| 管理后台 | Vue3 + Vite + Element Plus + ECharts | 3.5 / 8 / 2.14 / 6 |
| 可视化大屏 | Vue3 + TS + 百度MapGL + ECharts | - |
| 学生端 | uni-app (微信小程序 + H5 多端) | 3.x |
| 实时通信 | WebSocket (Spring WebSocket) | - |
| 认证 | JWT + BCrypt | - |
| 部署 | Docker Compose (MySQL + Redis) | - |

---

## 📋 当前开发状态

### ✅ 已完成
- [x] 后端核心模块 (认证/订单/菜品/资源/调度/自提柜/楼栋)
- [x] 调度算法引擎 (K-Means + TSP + SA)
- [x] 管理后台 12 个页面 (登录/看板/3D/订单/资源/调度/菜品/自提柜/楼栋/店铺/结算)
- [x] 可视化大屏 (百度地图真实校园 + 实时轨迹)
- [x] Docker Compose 基础设施编排
- [x] SQL 数据脚本 + 种子数据
- [x] 架构升级路线图

### 🔲 待建设
- [ ] 后端模块化重构 (DDD 分层)
- [ ] 业务闭环补全 (食堂接单/取餐码验证)
- [ ] STOMP 实时通信升级
- [ ] 二级缓存做实 (Caffeine + Redis)
- [ ] 算法深化 (无人机分离/取送顺序/实验框架)
- [ ] 学生端小程序 (uni-app)
- [ ] Prometheus + Grafana 监控
- [ ] 单元测试

详见 [docs/ARCHITECTURE_ROADMAP.md](docs/ARCHITECTURE_ROADMAP.md) 三阶段执行计划。

---

## 👥 小组协作

### 分支策略

```
main          ← 稳定版本，只接受 merge
  └── dev     ← 日常开发，功能合并到这里
       ├── feature/dispatch-algorithm   ← 调度算法板块
       ├── feature/order-workflow       ← 点餐闭环板块
       ├── feature/mp-app               ← 小程序板块
       ├── feature/stomp-websocket      ← 实时通信升级
       └── fix/xxx                       ← 修复类分支
```

### 工作流

```bash
# 1. 从 dev 拉最新代码
git checkout dev
git pull origin dev

# 2. 创建功能分支
git checkout -b feature/your-feature

# 3. 开发 & 提交
git add .
git commit -m "feat: 描述你的改动"

# 4. 推送 & 发起合并
git push origin feature/your-feature
# 在 GitHub 上创建 Pull Request → dev

# 5. 合并后删除分支
git branch -d feature/your-feature
```

### 提交规范

```
feat: 新功能
fix: 修复bug
refactor: 重构(不改变功能)
docs: 文档
style: 格式(不影响逻辑)
test: 测试
chore: 构建/工具/依赖
```

---

## 📖 文档索引

| 文档 | 说明 |
|------|------|
| [ARCHITECTURE_ROADMAP.md](docs/ARCHITECTURE_ROADMAP.md) | 🔑 架构升级路线图(必读) |
| [开发手册.md](开发手册.md) | 开发手册(需求来源/设计决策/实现状态) |
| [.env.example](.env.example) | 环境变量模板 |
| [docker-compose.yml](docker-compose.yml) | Docker 编排配置 |

---

## 🏫 关于

西安石油大学鄠邑校区 · 校园智能配送系统  
基于爽提云餐厅业务模式定制开发
