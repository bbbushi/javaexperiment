# 学生成绩管理系统

基于 Java 的控制台 + GUI 双模式学生成绩管理系统，纯标准库实现，零外部依赖。

## 快速开始

**环境要求**：JDK 17+

```bash
# 编译
javac model/*.java service/*.java util/*.java ui/*.java ui/gui/*.java ui/gui/tablemodel/*.java ui/gui/dialog/*.java

# 控制台模式（默认）
java ui.Main

# GUI 图形界面模式
java ui.Main --gui
```

首次运行无数据文件时会自动从空数据开始，退出时数据保存到 `students.txt` 和 `grades.txt`。删除这两个文件即可重置所有数据。

## 功能概览

| 模块 | 控制台模式 | GUI 模式 |
|------|-----------|---------|
| 学生管理 | 添加、删除、修改、按学号查询、按姓名模糊查询、列出全部 | 表格展示 + 实时搜索过滤 + 对话框增删改 + 双击编辑 |
| 成绩管理 | 录入、修改、删除、查看学生成绩及平均分 | 下拉选择学生 + 表格展示成绩 + 对话框增删改 + 自动计算平均分 |
| 统计报表 | 全部学生成绩单、按班级统计课程平均分 | JSplitPane 分屏：全部成绩单表格 + 班级课程筛选查询 |
| 数据持久化 | 启动自动加载、退出自动保存 | 菜单手动加载/保存 + 退出确认保存 |

## 项目结构

```
javaexperiment/
├── model/
│   ├── Person.java                  # 抽象基类（学号、姓名）
│   ├── Student.java                 # 学生类（extends Person, +班级）
│   ├── GradeEntry.java              # 成绩条目（不可变对象）
│   └── ReportData.java              # 统计报表 DTO (JDK 17+ Record)
├── service/
│   ├── StudentService.java          # 学生管理接口
│   ├── StudentServiceImpl.java      # 学生管理实现
│   ├── GradeService.java            # 成绩管理接口
│   ├── GradeServiceImpl.java        # 成绩管理实现
│   ├── StatisticsService.java       # 统计服务接口
│   ├── StatisticsServiceImpl.java   # 统计服务实现
│   ├── DataPersistenceService.java  # 持久化接口
│   └── DataPersistenceServiceImpl.java  # 持久化实现
├── ui/
│   ├── Main.java                    # 统一入口（根据 --gui 参数分发）
│   ├── ConsoleUI.java               # 控制台模式（菜单循环）
│   └── gui/
│       ├── GuiApp.java              # GUI 生命周期 & 服务装配
│       ├── MainWindow.java          # 主窗口 (JFrame + JTabbedPane)
│       ├── MainMenuBar.java         # 菜单栏（文件/帮助）
│       ├── StudentPanel.java        # 学生管理面板
│       ├── GradePanel.java          # 成绩管理面板
│       ├── StatisticsPanel.java     # 统计报表面板
│       ├── tablemodel/
│       │   ├── StudentTableModel.java
│       │   ├── GradeTableModel.java
│       │   └── StudentReportTableModel.java
│       └── dialog/
│           ├── StudentDialog.java   # 添加/编辑学生对话框
│           └── GradeDialog.java     # 添加/编辑成绩对话框
└── util/
    └── InputValidator.java          # 输入校验工具（控制台和 GUI 共用）
```

## 架构

### 四层分层设计

```
┌──────────────────────────────────┐
│ ui/                              │  ← 用户交互层
│   ConsoleUI / gui/*              │    控制台 + Swing GUI 双模式
├──────────────────────────────────┤
│ service/  (接口)                  │  ← 服务接口层（面向接口编程）
├──────────────────────────────────┤
│ service/*Impl                    │  ← 服务实现层
├──────────────────────────────────┤
│ model/                           │  ← 数据模型层
│ util/                            │  ← 工具层
└──────────────────────────────────┘
```

### 依赖关系（构造器注入，无框架）

```
Main (统一入口)
├── ConsoleUI                       # 控制台模式
└── GuiApp                         # GUI 模式
    └── MainWindow
        ├── StudentPanel    → StudentService + GradeService
        ├── GradePanel      → StudentService + GradeService
        ├── StatisticsPanel → StudentService + GradeService + StatisticsService
        └── MainMenuBar     → MainWindow

服务层依赖：
  StudentService         → StudentServiceImpl
  GradeService           → GradeServiceImpl（依赖 StudentService）
  StatisticsService      → StatisticsServiceImpl（依赖 StudentService + GradeService）
  DataPersistenceService → DataPersistenceServiceImpl（依赖 StudentService + GradeService）
```

控制台模式和 GUI 模式共享完全相同的服务层代码。

## 面向对象设计要点

### 继承体系

```
Person (抽象类)
  ├── id, name
  ├── getId() / getName() / setName()
  └── abstract toFileString()   ← 抽象方法，强制子类定义序列化格式

Student extends Person
  ├── + className
  ├── @Override toString()       → 控制台表格显示
  └── @Override toFileString()   → CSV 逗号分隔
```

### 接口与实现分离

四个服务模块全部采用接口→实现模式。UI 层字段声明为接口类型，运行时注入具体实现类：

- **StudentService** → StudentServiceImpl（学生 CRUD）
- **GradeService** → GradeServiceImpl（成绩 CRUD）
- **StatisticsService** → StatisticsServiceImpl（成绩统计）
- **DataPersistenceService** → DataPersistenceServiceImpl（文件读写）

### MVC 模式（GUI）

```
Model:      AbstractTableModel 子类
View:       JTable + JPanel + JScrollPane
Controller: Panel 中的 ActionListener → 委托给 Service 层
```

Model 通过 `fireTableDataChanged()` 自动通知 View 更新（观察者模式）。

## 核心数据结构

| 结构 | 选型 | 理由 |
|------|------|------|
| 学生主表 | `LinkedHashMap<String, Student>` | O(1) 按学号查找，保持插入顺序 |
| 成绩主表 | `LinkedHashMap<String, LinkedHashMap<String, Double>>` | 两层 O(1) 查找（学号 → 课程 → 分数） |
| 查询结果 | `ArrayList<Student>` | 有序、支持重复 |
| 班级去重 | `HashSet<String>` | O(1) 去重 |

### 不可变对象

`GradeEntry` 字段全部 `final`，不提供 setter，构造时完成所有校验。统计报表使用 JDK 17+ `Record` 类型作为不可变 DTO。

## 文件持久化

文件格式为 CSV 文本，`#` 开头的行为注释，加载时跳过。

**students.txt**：
```
# 学生数据文件 - 请勿手动编辑
# 格式: 学号,姓名,班级
S001,张三,计算机1班
S002,李四,软件工程2班
```

**grades.txt**：
```
# 成绩数据文件 - 请勿手动编辑
# 格式: 学号,课程名,分数
S001,Java程序设计,92.0
S001,数据结构与算法,85.0
```

设计特点：
- 每行独立 try-catch 解析，单行错误不阻塞其余行
- `FileNotFoundException` 被捕获，首次运行从空数据开始
- 加载成绩时校验学号是否存在于学生表
- GUI 模式通过 `SwingWorker` 异步读写，不阻塞主线程

## 异常处理策略

| 异常 | 触发场景 | 控制台处理 | GUI 处理 |
|------|----------|-----------|---------|
| `IllegalArgumentException` | 学号重复、参数为空 | 打印 "错误: ..." | `JOptionPane` 弹框 |
| `NoSuchElementException` | 记录不存在 | 打印 "错误: ..." | `JOptionPane` 弹框 |
| `NumberFormatException` | 分数格式错误 | 输入校验层拦截 | 输入校验层拦截 |
| `IOException` | 文件读写失败 | 打印错误信息 | `JOptionPane` 弹框 |

UI 层捕获所有异常，显示友好提示，永不崩溃。Service 层抛出明确的异常类型，由 UI 层统一处理。

## 线程安全（GUI）

Swing 单线程模型下的线程分配：

| 操作 | 线程 | 机制 |
|------|------|------|
| GUI 创建 | EDT | `SwingUtilities.invokeLater()` |
| 按钮点击 / 菜单操作 | EDT | `ActionListener` 在 EDT 回调 |
| 服务 CRUD | EDT | 纯内存操作，O(1)，无阻塞 |
| 文件加载/保存 | 后台线程 | `SwingWorker.doInBackground()` |
| 加载/保存完成后的 UI 刷新 | EDT | `SwingWorker.done()` |

## 关键设计决策

| 决策 | 选择 | 理由 |
|------|------|------|
| 集合类型 | LinkedHashMap | 保持插入顺序，O(1) 查找 |
| 成绩存储 | 嵌套 Map | 结构直观，查找高效 |
| 文件格式 | CSV 文本 | 人类可读可编辑，跨平台 |
| UI 模式 | 控制台 + GUI 双模式 | 控制台满足基本需求，GUI 提升易用性 |
| GUI 框架 | Swing | JDK 内置，零外部依赖 |
| 依赖注入 | 构造器注入 | 编译时检查依赖完整性 |
| 入口设计 | Main.java + --gui 参数 | 向后兼容，统一编译 |
| 包命名 | 简单包名（无反向域名） | 配合 `javac` 直接编译 |

## 级联删除

删除学生时自动调用 `gradeService.deleteAllGradesForStudent(id)` 清除该学生的全部成绩记录。GUI 模式在确认对话框中明确提示将级联删除。
