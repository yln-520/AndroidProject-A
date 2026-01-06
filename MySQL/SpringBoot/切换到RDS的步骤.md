# 切换到阿里云RDS的步骤

## 当前状态

由于 `UnknownHostException` 错误，已切换回本地MySQL。

## 切换到RDS前的准备工作

### 1. 检查RDS实例

1. 登录阿里云控制台
2. 进入 RDS 管理控制台
3. 找到实例ID：`rm-bp1hs34kldzb0fx4x`
4. 确认：
   - 实例状态：运行中
   - 实例类型：MySQL
   - 连接地址：确认是否正确

### 2. 测试网络连接

运行测试脚本：
```powershell
.\测试RDS连接.bat
```

### 3. 配置安全组

1. 在RDS控制台找到"数据安全性" → "白名单设置"
2. 添加你的公网IP到白名单
   - 或者添加 `0.0.0.0/0`（仅用于测试，不安全）

### 4. 配置安全组规则

1. 在ECS控制台找到对应的安全组
2. 添加入站规则：
   - 端口：3306
   - 协议：TCP
   - 源：你的IP地址或 `0.0.0.0/0`

### 5. 检查公网访问

1. 在RDS控制台确认是否开启公网访问
2. 如果只有内网地址，需要：
   - 使用同一VPC的ECS作为跳板
   - 或者开启公网访问（如果支持）

## 切换步骤

### 1. 确认连接测试通过

运行 `.\测试RDS连接.bat`，确认：
- DNS解析成功
- 端口连通性测试通过

### 2. 修改配置文件

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    # 阿里云RDS MySQL配置
    url: jdbc:mysql://rm-bp1hs34kldzb0fx4x.mysql.rds.aliyuncs.com:3306/shoucang?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: shoucang
    password: '@FHHao0123'
    
    # 本地MySQL配置（注释掉）
    # url: jdbc:mysql://localhost:3306/shoucang?...
```

### 3. 重启应用

```powershell
.\gradlew.bat clean bootRun
```

### 4. 验证连接

查看启动日志，确认：
- `HikariPool-1 - Start completed`
- `Started FavoriteApplication`

## 常见问题

### 问题1：UnknownHostException

**原因**：无法解析RDS主机名

**解决**：
- 检查网络连接
- 检查DNS配置
- 确认RDS实例存在

### 问题2：Communications link failure

**原因**：无法建立TCP连接

**解决**：
- 检查安全组规则
- 检查白名单
- 检查防火墙

### 问题3：Access denied

**原因**：用户名或密码错误

**解决**：
- 验证用户名和密码
- 检查数据库用户权限

## 建议

1. **开发阶段**：使用本地MySQL，避免网络问题
2. **测试阶段**：解决RDS连接问题后，切换到RDS测试
3. **生产环境**：确保RDS配置正确，使用内网连接（更安全）























