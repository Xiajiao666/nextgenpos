# NextGenPos · 《信息系统开发综合实践》交付仓库

姓名：林闻海　学号：202425710415

本仓库是课程十个迭代结束后的交付整理仓库，汇总了本机留存的后端骨架代码与迭代八、迭代九两个可独立运行的增量工程，并补充了部署方案。各迭代的完整过程以提交给语雀的迭代学习笔记 PDF 为准。

## 目录结构

```text
nextgenpos/
├── mis-server/                     # 初始阶段 s01-s03：Spring Boot 3 多模块后端骨架
│   ├── mis-common/                 #   ApiResponse、业务异常等通用底盘
│   ├── mis-infrastructure/         #   对象存储抽象（本地 / MinIO）
│   ├── mis-modules/
│   │   ├── mis-system/             #   商品分类 Category（MyBatis XML）
│   │   └── mis-product/            #   商品 Product（MyBatis-Plus + 分页）
│   └── mis-boot/                   #   启动模块、schema.sql、集成测试
├── iteration-modules/
│   ├── payment-adapter/            # 迭代八：多种支付方式（适配器模式），端口 8080
│   └── pricing-strategy/           # 迭代九：多种定价策略（策略 + 组合模式），端口 8081
├── deploy/                         # Docker Compose、Nginx 配置与 Ubuntu 部署手册
└── docs/screenshots/               # 支付、定价模块的真实运行截图
```

## 技术栈

- 后端：JDK 17、Spring Boot 3.2/3.3、Maven 多模块、MyBatis / MyBatis-Plus、Spring Data JPA（增量演示模块）
- 数据库：MySQL 8（课程主栈）；留存骨架与增量模块为便于本机验证使用 H2 内存库（MySQL 兼容模式）
- 前端：Vue 3 + TypeScript + Vite + Element Plus + Pinia + Vue Router + Axios + ECharts 5（迭代二、六）
- 中间件：Redis 7（缓存可选）、Nginx（静态资源与反向代理）
- 测试：JUnit 5、Spring Boot Test、MockMvc，覆盖 Service 单元测试、接口测试、集成测试

## 本地运行

### 1. 后端骨架 mis-server（s01-s03）

```bash
cd mis-server
mvn -s settings.xml spring-boot:run -pl mis-boot
# 默认 H2 内存库，启动后访问 http://localhost:8080/index.html
```

### 2. 支付模块 payment-adapter（迭代八）

```bash
cd iteration-modules/payment-adapter
mvn -s settings.xml spring-boot:run
# http://localhost:8080/  收银台选择现金 / 微信 / 支付宝（本地沙箱模拟器）
mvn -s settings.xml test
```

### 3. 定价模块 pricing-strategy（迭代九）

```bash
cd iteration-modules/pricing-strategy
mvn -s settings.xml spring-boot:run
# http://localhost:8081/  选择折扣 / 满减 / 二选一 / 折上折
mvn -s settings.xml test
```

两个增量模块的测试均全部通过（支付模块 18 个测试中的支付相关用例、定价模块 18 个测试）。

## 代码留存说明

课程前期（s01-s07）的代码在 AI 编程工具的迭代工作区中产生，本机目前仅完整留存 s01-s03 的 mis-server 骨架与 s08、s09 的独立验证工程；s04-s07 的设计、核心代码与测试过程完整记录在各迭代学习笔记 PDF 中。交付阶段将现存代码统一导入本 Git 仓库进行版本管理并打 `v1.0` 标签，提交日期均为 2026 年 12 月，未回填或伪造历史提交时间。

## 部署

见 [`deploy/部署手册.md`](deploy/部署手册.md)，提供 Ubuntu 直装与 Docker Compose 两套方案。当前版本已在 Windows 本机完成运行与测试验证，尚未购买云服务器，公网访问地址待部署后补充。
