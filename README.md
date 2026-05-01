# 闪电仓业务管理系统

闪电仓业务管理系统是一个面向社区前置仓、即时零售和仓配一体化场景的毕业设计项目。项目包含后台管理端、后端服务和消费者小程序端，覆盖商品、仓库、库存、采购、销售订单、波次、出库复核、系统权限、日志和经营分析等业务流程。

## 项目结构

```text
LightningWMS
├── LightningWMS-backend      # Spring Boot 后端服务
├── LightningWMS-frontend     # Vue2 后台管理端
├── LightningWMS-miniapp      # uni-app 微信小程序端
└── document                  # 毕业设计文档、数据库文档和阶段材料
```

## 技术栈

- 后端：Spring Boot 3.3、Spring Security、MyBatis-Plus、MySQL、Springdoc OpenAPI
- 后台前端：Vue 2、Vue Router、Vuex、Element UI、Axios、ECharts
- 小程序端：uni-app、微信小程序
- 文件存储：本地上传目录或阿里云 OSS
- 地图能力：高德地图 Web API

## 主要功能

- 系统管理：用户、角色、菜单、字典、参数、登录日志、操作日志
- 商品管理：商品分类、商品档案、上下架、图片维护
- 仓库管理：仓库、库区、库位、地图选址和库位状态
- 库存管理：实时库存、库存流水、安全库存和库存预警
- 采购管理：采购单、采购审核、采购入库
- 订单管理：销售订单、预订单、订单状态流转和支付超时取消
- 波次管理：按配送时段自动生成波次，支持波次发布和拣货任务
- 出库管理：拣货任务、出库单、出库复核、出库追踪
- 分析看板：经营数据概览、图表统计和 AI 经营分析
- 小程序端：登录注册、商品浏览、仓库选择、购物车、地址、下单、模拟微信支付

## 后端运行

后端工程位于 `LightningWMS-backend`。

1. 准备 JDK 21、Maven 和 MySQL。
2. 创建数据库，例如 `lightning_wms`。
3. 使用 `LightningWMS-backend/src/main/resources/db/schema-current.sql` 初始化当前表结构。
4. 复制或自行创建本地配置文件 `application-dev.yml`，配置数据库、微信、小程序、AI、OSS 等参数。
5. 在后端目录启动：

```bash
mvn spring-boot:run
```

默认服务地址：

```text
http://localhost:8080
```

接口文档地址：

```text
http://localhost:8080/swagger-ui.html
```

## 后台管理端运行

后台前端工程位于 `LightningWMS-frontend`。

```bash
cd LightningWMS-frontend
npm install
npm run dev
```

本地开发环境需要自行创建 `.env.development`，示例：

```env
VUE_APP_TITLE=闪电仓业务管理系统
VUE_APP_BASE_API=http://localhost:8080/api
VUE_APP_AMAP_WEB_KEY=你的高德WebKey
VUE_APP_AMAP_SECURITY_CODE=你的高德安全密钥
```

## 小程序端运行

小程序工程位于 `LightningWMS-miniapp`。

1. 使用 HBuilderX 打开 `LightningWMS-miniapp`。
2. 自行配置 `manifest.json` 中的微信小程序 AppID。
3. 自行配置 `config/index.js` 中的后端接口地址。
4. 运行到微信开发者工具。

真机调试时，`API_BASE_URL` 通常需要改为电脑局域网 IP 对应的后端地址，例如：

```js
export const API_BASE_URL = "http://192.168.1.10:8080";
```

## 配置与隐私说明

以下文件可能包含本地数据库密码、地图密钥、小程序 AppID、微信密钥、AI API Key、OSS 密钥或本机 IP，已加入 `.gitignore`，不建议提交到仓库：

- `LightningWMS-backend/src/main/resources/application-dev.yml`
- `LightningWMS-frontend/.env.development`
- `LightningWMS-frontend/.env.production`
- `LightningWMS-miniapp/config/index.js`
- `LightningWMS-miniapp/manifest.json`
- `.idea/`
- `.vscode/`
- `.run/`
- `logs/`
- `uploads/`

如果首次拉取项目后缺少这些文件，请根据本机环境自行创建。

## 数据库文件

- 当前建表文件：`LightningWMS-backend/src/main/resources/db/schema-current.sql`
- 开发初始化表结构：`LightningWMS-backend/src/main/resources/db/schema-dev.sql`
- 开发初始化数据：`LightningWMS-backend/src/main/resources/db/data-dev.sql`
- 数据库说明文档：`document/当前数据库介绍文档.md`

## 备注

本项目用于毕业设计和学习展示，重点体现仓储业务流程、前后端分离开发、小程序下单链路、权限控制、日志审计和数据分析能力。
