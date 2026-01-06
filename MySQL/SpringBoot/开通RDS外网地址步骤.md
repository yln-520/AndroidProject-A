# 开通阿里云RDS外网地址步骤

## 问题分析

你的RDS实例只有内网地址，没有外网地址，所以无法从本地电脑连接。

## 解决步骤

### 步骤1：开通外网地址

1. 在RDS控制台，找到"数据库连接"部分
2. 找到"外网地址"选项
3. 点击"开通外网地址"或"申请外网地址"按钮
4. 按照提示完成开通

**注意**：
- 开通外网地址可能需要几分钟时间
- 开通后会有外网地址和端口
- 外网地址格式类似：`rm-bp1hs34klzdb0fx4x.mysql.rds.aliyuncs.com:3306`

### 步骤2：配置白名单

1. 在RDS控制台，点击左侧"白名单与安全组"
2. 点击"添加白名单分组"或编辑现有分组
3. 添加你的公网IP地址
   - 可以添加 `0.0.0.0/0`（允许所有IP，仅用于测试，不安全）
   - 或者添加你的具体公网IP（更安全）

**如何查看你的公网IP**：
- 访问：https://www.ip138.com/
- 或者运行：`curl ifconfig.me`

### 步骤3：更新配置文件

开通外网地址后，你会得到一个新的外网地址。更新 `application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://[外网地址]:3306/shoucang?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: shoucang
    password: '@FHHao0123'
```

**注意**：外网地址可能和内网地址不同，请使用控制台显示的外网地址。

### 步骤4：测试连接

1. 运行测试脚本：
   ```powershell
   .\测试RDS连接.bat
   ```

2. 如果测试通过，重启应用：
   ```powershell
   .\gradlew.bat clean bootRun
   ```

## 安全建议

1. **生产环境**：不建议使用外网地址，应该使用内网连接
2. **开发测试**：可以使用外网地址，但建议：
   - 使用强密码
   - 限制白名单IP
   - 定期更换密码

## 如果无法开通外网地址

可能原因：
- RDS实例类型不支持外网地址
- 账户权限不足
- 地域限制

**替代方案**：
1. 使用ECS实例作为跳板（通过内网连接）
2. 继续使用本地MySQL进行开发
3. 使用VPN连接到阿里云VPC























