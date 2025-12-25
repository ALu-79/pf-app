# 个人理财 (Personal Finance)

一个功能完善的Android个人理财管理应用，帮助用户轻松记录和管理日常收支，提供直观的数据统计和便签功能。

## 功能特性

### 💰 记账管理
- **收入/支出记录**：快速记录每一笔收入和支出
- **分类管理**：支持多种收支类别，方便分类统计
- **自定义金额**：提供数字键盘输入，支持小数点
- **交易详情**：查看每笔交易的详细信息

### 📊 数据统计
- **月度统计**：按月查看收支情况
- **图表展示**：水平进度条图标统计各类别消费占比
- **排行榜**：查看各类别消费排行
- **每日汇总**：按日期分组显示每日收支明细

### 📝 便签功能
- **添加便签**：记录重要事项和备忘
- **便签列表**：查看所有便签
- **便签详情**：查看便签完整内容
- **搜索功能**：快速查找便签

### 👤 用户管理
- **用户注册**：创建新账户
- **用户登录**：安全登录系统
- **个人资料**：查看和编辑个人信息
- **数据隔离**：每个用户的数据独立存储

### 📤 数据导出
- **Excel导出**：将交易记录导出为Excel文件
- **便于备份**：方便数据备份和分析

## 技术栈

- **开发语言**：Java
- **最低SDK版本**：API 34 (Android 14)
- **目标SDK版本**：API 36 (Android 15)
- **数据库**：SQLite
- **UI框架**：Android原生UI组件
- **依赖管理**：Gradle

## 项目结构

```
app/
├── src/main/java/com/alu/pf/
│   ├── activity/          # Activity类
│   │   ├── LoginActivity.java          # 登录界面
│   │   ├── RegisterActivity.java       # 注册界面
│   │   ├── MainActivity.java           # 主界面
│   │   ├── AccountActivity.java        # 记账界面
│   │   ├── AmountInputActivity.java    # 金额输入界面
│   │   ├── ProfileActivity.java        # 个人资料界面
│   │   ├── SearchNoteActivity.java     # 搜索便签界面
│   │   ├── AddNoteActivity.java        # 添加便签界面
│   │   ├── NoteDetailActivity.java     # 便签详情界面
│   │   └── TransactionDetailActivity.java # 交易详情界面
│   ├── adapter/           # 适配器类
│   │   ├── GroupedTransactionAdapter.java # 分组交易适配器
│   │   ├── TransactionAdapter.java     # 交易列表适配器
│   │   ├── RankingAdapter.java         # 排行榜适配器
│   │   └── NoteAdapter.java            # 便签列表适配器
│   ├── fragment/          # Fragment类
│   │   ├── DetailFragment.java         # 明细Fragment
│   │   ├── ChartFragment.java          # 图表Fragment
│   │   ├── MineFragment.java           # 我的Fragment
│   │   └── NoteFragment.java           # 便签Fragment
│   ├── database/          # 数据库相关
│   │   └── DatabaseHelper.java          # 数据库帮助类
│   ├── model/             # 数据模型
│   │   ├── AccountRecord.java          # 记账记录模型
│   │   ├── Note.java                   # 便签模型
│   │   └── TransactionGroup.java       # 交易分组模型
│   └── utils/             # 工具类
│       ├── UserManager.java            # 用户管理工具
│       └── ExcelExporter.java          # Excel导出工具
└── res/                   # 资源文件
    ├── layout/            # 布局文件
    ├── values/            # 值资源
    └── drawable/          # 图片资源
```

## 安装说明

### 环境要求
- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 11 或更高版本
- Android SDK API 34 或更高版本
- Gradle 8.0 或更高版本

### 克隆项目
```bash
git clone https://github.com/ALu-79/pf-app.git
cd pf-app
```

### 构建项目
1. 使用Android Studio打开项目
2. 等待Gradle同步完成
3. 连接Android设备或启动模拟器
4. 点击运行按钮或执行以下命令：

```bash
./gradlew assembleDebug
```

### 安装APK
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 使用指南

### 首次使用
1. 启动应用后进入登录界面
2. 点击"注册"创建新账户
3. 填写用户名、密码等信息完成注册
4. 使用注册的账户登录

### 记账功能
1. 点击底部导航栏的"记账"标签
2. 选择支出或收入类别
3. 点击类别图标进入金额输入界面
4. 使用数字键盘输入金额
5. 点击确认完成记账

### 查看明细
1. 点击底部导航栏的"明细"标签
2. 查看月度收支统计
3. 点击月份切换查看不同月份的数据
4. 查看每日收支明细

### 查看图表
1. 点击底部导航栏的"图表"标签
2. 查看支出/收入的水平进度条统计
3. 查看各类别消费排行

### 便签功能
1. 点击底部导航栏的"便签"标签
2. 点击"+"按钮添加新便签
3. 输入便签标题和内容
4. 点击保存完成添加
5. 使用搜索功能查找便签

### 导出数据
1. 进入"我的"标签
2. 点击"导出数据"按钮
3. 选择导出格式
4. 数据将保存到设备存储

## 数据库设计

应用使用SQLite数据库存储数据，主要包含以下表：

### users表
- 存储用户信息（用户名、密码等）

### expenses表
- 存储支出记录

### incomes表
- 存储收入记录

### notes表
- 存储便签信息

## 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. Fork本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启Pull Request

## 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 作者

**ALu** - 项目开发者

## 致谢

感谢所有为本项目做出贡献的开发者。

## 联系方式

如有问题或建议，请通过以下方式联系：
- 提交Issue
- 发送邮件至：alu9740@163.com

## 更新日志

### v1.0.0 (2025-12-25)
- 初始版本发布
- 实现基本的记账功能
- 实现收支明细查看
- 实现图表统计
- 实现便签功能
- 实现用户管理
- 实现数据导出功能

---

**注意**：本应用仅供学习和个人使用，请勿用于商业用途。
