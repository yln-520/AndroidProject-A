# IP地址修改说明

## 📍 需要修改的位置

### 1. 主要配置文件（必须修改）
**文件路径：** `app/src/main/java/com/fenghaohao/a202305100107/finance/utils/NetworkConfigHelper.kt`

**第31行：**
```kotlin
private const val DEFAULT_DEVICE_URL = "http://192.168.155.190:8081/"
```
**修改为你的新IP地址，例如：**
```kotlin
private const val DEFAULT_DEVICE_URL = "http://你的新IP:8081/"
```

### 2. 备用配置文件（建议也修改）
**文件路径：** `app/src/main/java/com/fenghaohao/a202305100107/finance/data/network/RetrofitClient.kt`

**第25行：**
```kotlin
?: "http://192.168.155.190:8081/" // 默认地址（真机使用，如果context为null则使用此地址）
```
**修改为你的新IP地址，例如：**
```kotlin
?: "http://你的新IP:8081/" // 默认地址（真机使用，如果context为null则使用此地址）
```

## 🔍 如何查看当前IP地址

### Windows系统：
1. 打开 **PowerShell** 或 **CMD**
2. 运行命令：`ipconfig`
3. 查找对应的网络适配器：
   - **WiFi连接**：查找 "无线局域网适配器 WLAN" 下的 "IPv4 地址"
   - **热点连接**：查找对应适配器的 "IPv4 地址"
     - Windows热点：通常是 `192.168.137.1`
     - 手机热点：可能是 `192.168.43.1` 或 `192.168.173.1`

### 示例输出：
```
无线局域网适配器 WLAN:
   IPv4 地址 . . . . . . . . . . . . : 192.168.1.100  ← 使用这个IP
```

## 🚀 方法2：使用应用内自动检测（推荐）

应用已内置**自动IP检测功能**，无需修改代码：

1. **打开应用**
2. **进入"我的"页面**
3. **点击"网络诊断"**（如果有这个选项）
4. **应用会自动检测可用的服务器IP**
5. **如果检测到新IP，点击"切换"即可**

## ⚠️ 注意事项

1. **确保Spring Boot服务器正在运行**
2. **确保服务器绑定到 `0.0.0.0`**（不是 `localhost`）
   - 检查 `application.yml` 或 `application.properties`：
   ```yaml
   server:
     address: 0.0.0.0
     port: 8081
   ```
3. **确保防火墙允许8081端口**
4. **修改后需要重新编译运行应用**

## 📝 常见IP地址类型

- **模拟器**：`10.0.2.2:8081`（自动识别，无需修改）
- **同一WiFi**：查看 `ipconfig` 中WLAN的IPv4地址
- **Windows热点**：通常是 `192.168.137.1:8081`
- **手机热点**：查看电脑在热点中的IP地址

## 🔧 快速测试

修改IP后，可以在手机浏览器中测试：
```
http://你的IP:8081/api/test/ping
```

如果返回JSON响应，说明IP配置正确！







