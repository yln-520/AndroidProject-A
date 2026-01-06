# 校园二手交易/失物招领平台

## 项目概述

这是一个完整的校园二手交易平台Android应用，使用Kotlin开发，实现了用户注册登录、商品发布、搜索排序、收藏、即时通讯和基于位置的物品雷达等功能。

## 技术架构

### 1. 网络层
- **Retrofit + OkHttp**: 用于网络请求
- **Gson**: JSON序列化/反序列化
- **JWT Token认证**: 使用TokenManager管理用户认证

### 2. 数据层
- **Room数据库**: 本地数据存储（商品、收藏、消息）
- **Repository模式**: 数据仓库层，统一管理网络和本地数据
- **Flow**: 响应式数据流

### 3. UI层
- **ViewBinding**: 视图绑定
- **Material Design**: Material组件库
- **RecyclerView**: 列表展示
- **Fragment**: 模块化UI

### 4. 功能模块
- **用户认证**: 登录/注册（JWT Token）
- **商品管理**: 发布、浏览、搜索、排序
- **图片处理**: 多图上传、压缩
- **收藏功能**: 本地SQLite + 云端同步
- **即时通讯**: 简化版聊天功能
- **地图功能**: 高德地图SDK，物品雷达

## 核心功能实现

### 1. 用户注册/登录
- **文件位置**: 
  - `ui/auth/LoginActivity.kt`
  - `ui/auth/RegisterActivity.kt`
- **功能**: JWT Token认证机制，自动保存Token

### 2. 商品发布
- **文件位置**: `ui/PublishActivity.kt`
- **功能**: 
  - 支持商品/失物招领两种类型
  - 多图上传（需要添加图片选择器）
  - 图片压缩（ImageCompressor工具类）
  - 位置信息录入

### 3. 首页瀑布流
- **文件位置**: `ui/home/HomeFragment.kt`
- **功能**:
  - 商品列表展示
  - 分类筛选（全部/商品/失物招领）
  - 关键词搜索
  - 价格排序（升序/降序）
  - 时间排序

### 4. 商品详情页
- **文件位置**: `ui/detail/ItemDetailActivity.kt`
- **功能**:
  - 商品详情展示
  - 收藏功能（本地+云端同步）
  - 联系卖家

### 5. 即时通讯
- **文件位置**: `ui/chat/ChatActivity.kt`
- **功能**:
  - 文字消息发送
  - 消息列表展示
  - 本地存储 + 云端同步

### 6. 物品雷达（地图）
- **文件位置**: `ui/map/MapActivity.kt`
- **功能**:
  - 高德地图集成
  - 当前位置定位
  - 附近物品展示
  - 地图标记

## 数据库设计

### ItemEntity (商品表)
- id, title, description, price, type
- images, publisherId, publisherName
- publishTime, contact, location
- latitude, longitude, viewCount, favoriteCount
- isFavorite, synced

### FavoriteEntity (收藏表)
- itemId, addTime, synced

### MessageEntity (消息表)
- id, title, content, senderId, senderName
- receiverId, time, isRead, type
- itemId, synced

## API接口设计

### 用户相关
- `POST /api/auth/register` - 注册
- `POST /api/auth/login` - 登录
- `GET /api/user/profile` - 获取用户信息

### 商品相关
- `GET /api/items` - 获取商品列表（支持分页、搜索、排序）
- `GET /api/items/{id}` - 获取商品详情
- `POST /api/items` - 创建商品
- `POST /api/items/{id}/images` - 上传图片
- `GET /api/items/nearby` - 获取附近商品

### 收藏相关
- `POST /api/favorites/{itemId}` - 添加收藏
- `DELETE /api/favorites/{itemId}` - 取消收藏
- `GET /api/favorites` - 获取收藏列表

### 消息相关
- `GET /api/messages` - 获取消息列表
- `GET /api/messages/{userId}` - 获取聊天记录
- `POST /api/messages` - 发送消息

## 配置说明

### 1. 服务器地址
在 `data/network/RetrofitClient.kt` 中修改 `BASE_URL`:
```kotlin
private const val BASE_URL = "http://your-server.com/"
```

### 2. 高德地图API Key
在 `AndroidManifest.xml` 中配置:
```xml
<meta-data
    android:name="com.amap.api.v2.apikey"
    android:value="YOUR_AMAP_API_KEY" />
```

### 3. 权限配置
已自动配置以下权限：
- 网络权限
- 位置权限
- 存储权限
- 相机权限

## 待完善功能

1. **图片选择器**: 需要集成图片选择库（如ImagePicker）
2. **图片上传**: 完善多图上传到服务器的逻辑
3. **WebSocket**: 实现实时消息推送
4. **搜索优化**: 添加更多搜索条件和筛选
5. **用户头像**: 支持用户头像上传和显示

## 使用说明

1. **首次使用**: 需要注册账号
2. **发布商品**: 点击首页右下角的"+"按钮
3. **查看详情**: 点击商品卡片查看详情
4. **收藏商品**: 在详情页点击收藏按钮
5. **查看地图**: 在"我的"页面添加地图入口（需要自行添加）
6. **聊天功能**: 在商品详情页点击"联系卖家"

## 注意事项

1. 确保服务器API已实现对应的接口
2. 高德地图需要申请API Key
3. 图片上传需要服务器支持文件上传接口
4. 所有网络请求都使用JWT Token认证

## 项目结构

```
app/
├── data/
│   ├── local/          # 本地数据库
│   ├── network/        # 网络请求
│   ├── model/          # 数据模型
│   └── repository/     # 数据仓库
├── ui/
│   ├── auth/           # 登录注册
│   ├── home/           # 首页
│   ├── detail/         # 商品详情
│   ├── chat/           # 聊天
│   ├── map/            # 地图
│   └── mine/           # 我的
└── utils/              # 工具类
```

## 开发环境

- Android Studio
- Kotlin 1.8+
- Min SDK: 21
- Target SDK: 34
- Compile SDK: 34



