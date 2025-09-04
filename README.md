# 无限扫描 (Unlimited Scans)

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://android.com)
[![API](https://img.shields.io/badge/API-24%2B-brightgreen.svg)](https://android-arsenal.com/api?level=24)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

一个功能强大的Android网络安全分析工具，集成了网络扫描、蓝牙发现、端口分析和连接压力测试功能。

## ✨ 核心功能

### 🌐 网络扫描
- **网络信息**：WiFi SSID、BSSID、信号强度、连接速度
- **主机发现**：本地网络段活跃主机扫描
- **端口检测**：常用端口开放状态检测
- **网络接口**：本机IP地址和网络接口信息
- **实时监控**：网络状态变化实时更新

### 📱 蓝牙扫描
- **设备发现**：扫描附近的蓝牙设备
- **设备信息**：名称、MAC地址、设备类别、配对状态
- **已配对设备**：查看和管理已配对设备
- **状态监控**：蓝牙适配器状态实时监控
- **分类显示**：按设备类型智能分类

### 🔍 端口扫描器
- **专业端口库**：27个常用端口及详细说明
- **服务识别**：自动识别端口对应的服务类型
- **分类标签**：Web服务、数据库、远程访问等分类显示
- **快速设置**：本机、路由器、Google DNS快捷按钮
- **实时扫描**：显示扫描进度和开放端口统计

### ⚡ 连接压力测试
- **性能测试**：TCP连接建立速度和稳定性测试
- **并发控制**：1-100个同时连接，1-10000总连接数
- **实时统计**：成功率、响应时间、连接速率监控
- **详细分析**：最小/平均/最大响应时间统计
- **安全设计**：正常连接，自动资源清理

## 权限要求

应用需要以下权限：
- `INTERNET` - 访问网络
- `ACCESS_NETWORK_STATE` - 获取网络状态
- `ACCESS_WIFI_STATE` - 获取WiFi状态
- `BLUETOOTH` - 基础蓝牙功能
- `BLUETOOTH_ADMIN` - 蓝牙管理
- `ACCESS_FINE_LOCATION` - 精确位置（蓝牙扫描需要）
- `ACCESS_COARSE_LOCATION` - 粗略位置
- `BLUETOOTH_SCAN` - 蓝牙扫描（Android 12+）
- `BLUETOOTH_ADVERTISE` - 蓝牙广播（Android 12+）
- `BLUETOOTH_CONNECT` - 蓝牙连接（Android 12+）

## 系统要求

- Android 7.0 (API 24) 或更高版本
- 支持蓝牙的设备

## 安装和构建

1. 克隆项目到本地
2. 使用Android Studio打开项目
3. 等待Gradle同步完成
4. 连接Android设备或启动模拟器
5. 点击运行按钮构建和安装应用

## 📱 界面截图

| 网络扫描 | 蓝牙扫描 | 端口扫描 | 压力测试 |
|---------|---------|---------|---------|
| 网络信息和主机发现 | 蓝牙设备发现 | 专业端口分析 | 连接性能测试 |

## 🚀 快速开始

### 下载安装
1. 从 [Releases](https://github.com/Ludan-daye/Unlimited-scans/releases) 下载最新版APK
2. 在Android设备上安装APK
3. 首次启动时授予必要权限

### 基本使用
1. **网络扫描**：查看WiFi信息，发现网络中的活跃主机
2. **蓝牙扫描**：发现附近蓝牙设备，查看设备详情
3. **端口扫描**：输入IP地址，扫描目标主机开放的端口
4. **压力测试**：测试目标服务的连接性能和稳定性

## ⚠️ 使用须知

### 合法使用
- ✅ **教育学习**：网络安全知识学习和技能提升
- ✅ **系统测试**：测试自己拥有的网络和设备
- ✅ **性能评估**：评估网络服务性能和稳定性
- ✅ **安全审计**：在获得授权的情况下进行安全评估

### 使用限制
- ❌ **未授权扫描**：不要扫描他人网络和设备
- ❌ **恶意攻击**：不要用于任何形式的网络攻击
- ❌ **违法行为**：遵守当地法律法规

### 技术限制
- 网络扫描功能受Android系统安全策略限制
- 蓝牙扫描需要启用蓝牙和位置权限（Android 6.0+）
- 不同设备和系统版本功能表现可能有差异
- 压力测试仅进行正常TCP连接，不发送恶意数据

## 🛠️ 技术规格

| 项目 | 详情 |
|------|------|
| **开发语言** | Java |
| **最低Android版本** | 7.0 (API 24) |
| **目标Android版本** | 14 (API 34) |
| **构建工具** | Gradle 8.0 |
| **界面框架** | ViewPager2 + Fragment |
| **权限管理** | 运行时权限请求 |

## 🏗️ 项目架构

```
📦 无限扫描
├── 🌐 网络扫描模块
│   ├── NetworkScanner.java        # 网络扫描核心
│   ├── NetworkScanFragment.java   # 网络扫描界面
│   └── IP发现和端口检测逻辑
├── 📱 蓝牙扫描模块  
│   ├── BluetoothScanner.java      # 蓝牙扫描核心
│   ├── BluetoothScanFragment.java # 蓝牙扫描界面
│   └── 设备发现和分类逻辑
├── 🔍 端口扫描器
│   ├── PortScanFragment.java      # 端口扫描界面
│   ├── PortInfo.java              # 端口信息库
│   ├── PortScanResult.java        # 扫描结果模型
│   └── PortScanAdapter.java       # 结果显示适配器
├── ⚡ 压力测试模块
│   ├── ConnectionStressTest.java  # 压力测试核心
│   ├── StressTestFragment.java    # 压力测试界面
│   └── 性能统计和监控逻辑
└── 🎨 通用组件
    ├── MainActivity.java          # 主界面和导航
    ├── LogEntry.java             # 通用日志模型
    └── LogAdapter.java           # 通用日志适配器
```

## 🤝 贡献指南

欢迎提交Issue和Pull Request！

### 开发环境设置
1. 克隆项目：`git clone https://github.com/Ludan-daye/Unlimited-scans.git`
2. 使用Android Studio打开项目
3. 同步Gradle依赖
4. 连接测试设备或启动模拟器

### 提交规范
- 使用清晰的commit信息
- 遵循现有代码风格
- 添加必要的测试和文档
- 确保不引入安全风险

## 📄 开源协议

本项目采用 [Apache License 2.0](LICENSE) 开源协议。

## ⚖️ 免责声明

本应用仅用于**教育学习**和**合法的网络安全测试**目的。使用者应当：
- 遵守当地法律法规
- 仅在授权范围内使用
- 承担使用风险和后果

开发者不对任何滥用行为承担法律责任。