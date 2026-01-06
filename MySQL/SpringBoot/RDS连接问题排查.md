# 阿里云RDS连接问题排查

## 错误信息

```
java.net.UnknownHostException: rm-bp1hs34kldzb0fx4x.mysql.rds.aliyuncs.com
```

## 问题分析

### 1. DNS解析失败

**可能原因**：
- 网络无法访问外网
- DNS服务器无法解析阿里云域名
- RDS实例不存在或已删除

**解决方法**：
1. 测试DNS解析：
   ```powershell
   nslookup rm-bp1hs34kldzb0fx4x.mysql.rds.aliyuncs.com
   ```

2. 如果解析失败，检查：
   - 网络连接是否正常
   - 是否可以访问其他外网地址
   - DNS服务器配置是否正确

### 2. 网络连接问题

**可能原因**：
- 防火墙阻止了连接
- 需要使用VPN或代理
- 网络环境限制

**解决方法**：
1. 测试端口连通性：
   ```powershell
   Test-NetConnection -ComputerName rm-bp1hs34kldzb0fx4x.mysql.rds.aliyuncs.com -Port 3306
   ```

2. 检查防火墙设置

### 3. RDS实例问题

**可能原因**：
- RDS实例不存在
- RDS实例已删除
- RDS实例已暂停

**解决方法**：
1. 登录阿里云控制台
2. 检查RDS实例状态
3. 确认实例ID和连接地址

## 临时解决方案

### 方案1：切换回本地MySQL（推荐用于开发测试）

修改 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    # 使用本地MySQL
    url: jdbc:mysql://localhost:3306/shoucang?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: '1234'
```

### 方案2：检查并修复RDS连接

1. **登录阿里云控制台**
   - 进入 RDS 管理控制台
   - 找到你的RDS实例

2. **检查实例状态**
   - 确认实例正在运行
   - 确认实例类型和版本

3. **检查连接地址**
   - 确认连接地址是否正确
   - 如果是内网地址，需要确保在同一VPC
   - 如果是公网地址，需要确保已开启公网访问

4. **检查安全组**
   - 确认安全组规则允许3306端口
   - 确认源IP是否在白名单中

5. **检查白名单**
   - 添加你的公网IP到白名单
   - 或者添加 `0.0.0.0/0`（不推荐，仅用于测试）

## 测试步骤

### 1. 运行连接测试脚本

```powershell
.\测试RDS连接.bat
```

### 2. 根据测试结果

- **如果DNS解析失败**：检查网络和DNS配置
- **如果端口测试失败**：检查防火墙和安全组
- **如果都失败**：使用本地MySQL进行开发测试

### 3. 如果无法连接RDS

建议先使用本地MySQL完成开发和测试，等网络问题解决后再切换到RDS。

## 推荐操作

1. **立即操作**：切换到本地MySQL，继续开发测试
2. **后续操作**：解决RDS连接问题后，再切换回RDS























