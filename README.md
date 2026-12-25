# 本地生活商家点评平台

一个面向本地生活场景的商家点评全栈项目：用户可以浏览商家、搜索筛选、写评价、收藏和点赞；管理员可以审核商家与评价、管理用户、分类、首页轮播图，并查看运营统计。

第一阶段范围是 **用户端 + 管理端**。商家工作台、商家回复和 Redis 缓存属于第二阶段，当前尚未实现。

## 页面预览

| 用户端 | 管理端 |
| --- | --- |
| ![首页](docs/home-page.png) | ![数据概览](docs/admin-dashboard.png) |
| ![发现好店](docs/merchant-list-page.png) | ![商家管理](docs/admin-merchants.png) |
| ![商家详情](docs/merchant-detail-page.png) | ![评价审核](docs/admin-reviews.png) |

更多页面截图见 [docs](docs)，包括登录、注册、个人中心等。

## 已完成功能

### 用户端

- 注册、登录、退出登录，JWT 登录状态持久化
- 首页轮播图、商家分类、人气商家列表
- 商家列表：关键词、分类、城市、区县、人均价格、最低评分筛选
- 商家列表支持评分/人气/人均排序与分页
- 商家详情：图片轮播、基础信息、地址、营业时间、联系电话
- 评价列表、评分展示、图片预览
- 登录用户可以收藏/取消收藏、点赞/取消点赞
- 发布评价，支持最多 6 张图片上传，提交后进入待审核状态
- 我的收藏、我的评价、个人中心
- 路由守卫：未登录访问个人页面时跳转登录页，登录后回到原页面

### 管理端

- 数据概览：用户、商家、评价、收藏、浏览量和待处理数量
- ECharts 图表：分类商家分布、评分分布、近 7 天评价趋势
- 商家管理：搜索、审核状态/上架状态筛选、详情查看、审核通过/拒绝、上架/下架
- 评价审核：按状态筛选、查看评价详情与图片、审核通过/拒绝
- 用户管理：关键词/角色/状态筛选、启用/禁用账号
- 分类管理：新增、编辑、删除、启用/停用、排序
- 轮播图管理：新增、编辑、删除、图片上传、跳转地址、排序、启用/停用
- 管理员路由权限控制，非管理员不能进入管理后台

### 平台与安全

- 自定义 JWT 拦截器，支持 Bearer Token
- 每次受保护请求都会回查用户状态，禁用用户的旧 Token 会立即失效
- BCrypt 密码哈希
- 管理员接口统一校验 `ADMIN` 角色
- 商家审核通过后自动上架，拒绝后自动下架
- 评价审核通过或拒绝后会重新计算商家的平均评分与评价数
- 图片上传本地存储，图片地址由服务端校验
- 逻辑外键 + 索引；收藏和点赞通过唯一索引防止重复关系

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Java 21、Spring Boot 4.1.4、Spring MVC、MyBatis-Plus 3.5.19、Jakarta Validation、Lombok |
| 鉴权 | JJWT 0.13.0、BCrypt（spring-security-crypto） |
| 数据库 | MySQL 8.4 |
| 前端 | Vue 3.5、Vue Router 4、Pinia 3、Axios 1.23、Element Plus 2.14 |
| 可视化 | ECharts 5.6 |
| 构建 | Maven、Vite 6、Terser |
| 测试 | PowerShell/HTTP 接口测试、Puppeteer 无头浏览器端到端验证 |

## 项目结构

```text
本地生活商家点评平台/
├─ backend/
│  ├─ src/main/java/com/locallife/
│  │  ├─ common/            统一返回、异常处理
│  │  ├─ config/            MyBatis-Plus、Web 配置
│  │  ├─ controller/        用户端、管理端接口
│  │  ├─ dto/               请求和响应对象
│  │  ├─ entity/            数据库实体
│  │  ├─ mapper/            MyBatis-Plus Mapper
│  │  ├─ security/          JWT、拦截器、登录上下文
│  │  └─ service/           业务逻辑
│  ├─ src/main/resources/
│  │  ├─ db/                建表和初始数据 SQL
│  │  └─ application.yml
│  └─ uploads/demo/         演示用商家和轮播图图片
├─ frontend/
│  ├─ src/
│  │  ├─ api/               Axios 与接口封装
│  │  ├─ components/        MerchantCard、AuthShell 等
│  │  ├─ router/            路由和权限守卫
│  │  ├─ stores/            Pinia 用户状态
│  │  ├─ styles/            全局、登录页、用户子页、管理端样式
│  │  ├─ utils/             日期、评分、状态等格式化工具
│  │  └─ views/
│  │     ├─ admin/          管理后台页面
│  │     ├─ HomeView.vue
│  │     ├─ MerchantListView.vue
│  │     ├─ MerchantDetailView.vue
│  │     ├─ LoginView.vue / RegisterView.vue
│  │     ├─ ProfileView.vue / MyFavoritesView.vue / MyReviewsView.vue
│  │     └─ ...
│  ├─ public/
│  ├─ vite.config.js
│  └─ package.json
├─ docs/                    截图、数据库图和面试材料
└─ README.md
```

## 数据库设计

共 9 张业务表：

- `users`：用户与角色（USER / MERCHANT / ADMIN）
- `categories`：商家分类
- `merchants`：商家、审核状态、上架状态、评分和浏览数
- `merchant_images`：商家详情图片
- `reviews`：评价、审核状态、点赞数和商家回复预留字段
- `review_images`：评价图片
- `review_likes`：评价点赞
- `favorites`：用户收藏商家
- `banners`：首页轮播图

设计要点：

- 使用逻辑外键，不建物理外键；重要关联字段和筛选字段建立索引
- `favorites(user_id, merchant_id)` 与 `review_likes(review_id, user_id)` 使用唯一索引
- 评价状态：`0-待审核`、`1-已通过`、`2-已拒绝/隐藏`
- 商家状态：审核通过后才能上架，公开接口只返回已通过且已上架的商家
- 商家评分字段由评价审核服务维护，避免每次列表查询都做聚合计算

建表与初始数据脚本在 `backend/src/main/resources/db/`。

## 核心设计

### 认证与权限

- 登录成功后返回 JWT，前端保存到 `localStorage`，Axios 请求拦截器自动添加 `Authorization: Bearer <token>`
- `JwtInterceptor` 解析 Token 后，会查询数据库确认用户仍然存在且状态正常，并重新构造登录上下文
- 后台接口要求 `ADMIN` 角色；管理员不能禁用自己
- 前端路由守卫同时处理游客页、登录页和管理员页

### 评价审核闭环

1. 用户提交评价，状态为待审核
2. 管理员审核通过后，评价进入公开列表
3. 审核通过/拒绝后，服务层重新统计该商家所有已通过评价的平均分和数量
4. 商家列表的评分、评价数，以及首页统计均使用维护后的结果

### 查询与分页

- 商家列表通过 MyBatis-Plus `LambdaQueryWrapper` 拼接条件，支持关键词、分类、城市、区县、价格区间、最低评分
- 支持评分优先、人气优先、人均价格升降序
- 分页使用 MyBatis-Plus 分页插件
- 评价列表与我的评价使用批量查询补齐评价人昵称、头像、商家名称和封面，避免 N+1 查询

### 图片上传

- 用户评价、管理员轮播图都复用 `/api/upload/image`
- 图片保存到本地 `backend/uploads`，访问路径为 `/uploads/...`
- 评价和轮播图保存时校验图片地址和数量

### 管理端数据可视化

- `/api/admin/stats/overview` 返回整体统计
- `/api/admin/stats/categories` 返回分类商家分布
- `/api/admin/stats/ratings` 返回评分分布
- `/api/admin/stats/reviews/trend` 返回最近 N 天评价趋势
- 管理端用 ECharts 展示分类柱状图、评分柱状图和评价趋势折线图

## 主要接口

| 模块 | 接口 |
| --- | --- |
| 认证 | `POST /api/auth/register`、`POST /api/auth/login`、`GET /api/auth/me` |
| 公共数据 | `GET /api/categories`、`GET /api/merchants`、`GET /api/merchants/{id}`、`GET /api/merchants/{id}/reviews`、`GET /api/banners` |
| 用户评价 | `POST /api/user/reviews`、`GET /api/user/reviews` |
| 收藏 | `GET /api/user/favorites`、`GET/POST/DELETE /api/user/favorites/{merchantId}` |
| 点赞 | `GET/POST/DELETE /api/user/reviews/{reviewId}/like` |
| 上传 | `POST /api/upload/image` |
| 管理商家 | `GET /api/admin/merchants`、`GET /api/admin/merchants/{id}`、`PUT /api/admin/merchants/{id}/audit`、`PUT /api/admin/merchants/{id}/online` |
| 管理评价 | `GET /api/admin/reviews`、`PUT /api/admin/reviews/{id}/audit` |
| 管理用户 | `GET /api/admin/users`、`PUT /api/admin/users/{id}/status` |
| 管理分类 | `GET/POST /api/admin/categories`、`PUT/DELETE /api/admin/categories/{id}` |
| 管理轮播图 | `GET/POST /api/admin/banners`、`PUT/DELETE /api/admin/banners/{id}` |
| 统计 | `GET /api/admin/stats/overview`、`categories`、`ratings`、`reviews/trend` |

## 本地运行

### 环境

- Java 21
- Maven 3.9+
- MySQL 8+
- Node.js 20.20+（安装依赖时可能出现 `@vueuse/core` 的 Node >= 22 引擎警告，实测当前构建和运行正常）

### 1. 数据库

创建数据库 `local_life_review`，按顺序执行：

1. `backend/src/main/resources/db/schema.sql`
2. `backend/src/main/resources/db/seed.sql`
3. `backend/src/main/resources/db/seed_merchants.sql`
4. `backend/src/main/resources/db/seed_merchant_images.sql`
5. `backend/src/main/resources/db/seed_banners.sql`

数据库连接默认配置在 `backend/src/main/resources/application.yml`。

### 2. 后端

在 IDEA 中打开 `backend` 文件夹，运行 `LocalLifeBackendApplication`，或执行：

```bash
mvn spring-boot:run
```

后端默认地址：http://localhost:8080

### 3. 前端

在 IDEA 中打开 `frontend` 文件夹，安装依赖后启动：

```bash
npm install
npm run dev
```

前端默认地址：http://localhost:5173

Vite 已配置 `/api`、`/uploads` 代理到 `http://localhost:8080`。如需指向其他后端，可设置 `VITE_API_TARGET` 环境变量。

### 演示账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `123456` |
| 普通用户 | `demo` | `123456` |

管理员登录后会进入管理后台，也可以在右上角用户菜单里切换个人中心和管理后台。

## 验证记录

- 后端接口测试：商家审核、上下架、用户禁用/恢复、分类 CRUD、轮播图 CRUD、统计接口全部通过
- 浏览器端到端验证：登录、注册、路由守卫、收藏/取消收藏、点赞/取消点赞、带图片评价提交、管理员审核、商家上下架、分类 CRUD、轮播图上传/新增/删除、用户启用/禁用
- 构建验证：后端 `mvn package`、前端 `npm run build` 均通过
- 测试使用克隆数据库，测试完成后已删除克隆库和临时账号，当前演示数据未被测试污染

## 第二阶段规划

- 商家工作台：商家资料、图片管理、评价回复
- Redis 缓存：商家详情、分类、轮播图、热门商家列表；设计缓存失效策略
- 更完善的权限体系、限流、文件存储和安全审计
- 自动化测试和部署脚本

## 面试材料

面试讲解、项目介绍话术、核心难点和常见追问见：

- [docs/面试讲解.md](docs/面试讲解.md)

数据库结构图和其他过程截图见 `docs/`。
