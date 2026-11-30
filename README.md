# 📱 Android Intent 综合实验（实验四）

## 📖 项目简介

本项目是《Android 移动应用开发》**实验四：Android Intent** 的完整实现。项目围绕 Android 组件通信核心机制 **Intent** 展开，通过“主导航 + 两大功能实验模块”的结构，完整实践了**显式 Intent 页面路由**、**基于 Activity Result API 的系统 Photo Picker 图片选择与预览**，以及**隐式 Intent 跨应用调用系统能力**（浏览器、拨号、短信、地图、邮件、系统分享、系统设置）等典型开发场景，并统一接入 Edge-to-Edge 沉浸式显示与异常容错处理。

---

## 🛠️ 开发环境与依赖

- **项目结构**：单模块 Android 应用（Java 11，Gradle Kotlin DSL）
- **Application ID / Namespace**：`org.fjnu.androidintent`
- **Min SDK**：API 24（Android 7.0）　**Target / Compile SDK**：API 37
- **AGP**：9.5.3　**Gradle**：9.9.2
- **核心依赖**：
  - `androidx.appcompat:appcompat:1.6.1`（`AppCompatActivity`）
  - `com.google.android.material:material:1.10.0`（Material 3 主题、`MaterialButton`、`MaterialCardView`）
  - `androidx.activity:activity-ktx:1.13.0`（`EdgeToEdge`、`ActivityResultLauncher`、`PickVisualMedia`）
  - `androidx.constraintlayout:constraintlayout:2.2.2`

---

## 📍 主导航界面（显式 Intent）

**实现文件**：[MainActivity.java](app/src/main/java/org/fjnu/androidintent/MainActivity.java) / [activity_main.xml](app/src/main/res/layout/activity_main.xml)

主界面作为应用入口，提供两个实验模块的导航按钮，通过**显式 Intent**（`new Intent(MainActivity.this, TargetActivity.class)`）明确指定目标 Activity 类，实现应用内页面跳转。

<div align="center">
  <img src="./screenshots/main_nav.png" width="260" alt="主导航界面" />
</div>

---

## 🧪 实验模块详细解析

### 实验一：Photo Picker 图片选择与预览

**实现文件**：[PhotoPickerActivity.java](app/src/main/java/org/fjnu/androidintent/PhotoPickerActivity.java) / [activity_photo_picker.xml](app/src/main/res/layout/activity_photo_picker.xml)

#### 基本功能
1. **现代照片选择器接入**：采用 Jetpack **Activity Result API**，通过 `registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), callback)` 注册回调，点击“选择图片”后构造 `PickVisualMediaRequest`（限定 `ImageOnly`）拉起系统 Photo Picker，**无需手动申请外部存储读取权限**，符合 Android 13+ 隐私规范。
2. **动态预览与交互反馈**：
   - 初始状态：圆角 `MaterialCardView` 预览区展示“暂无图片”占位文案，按钮显示“选择图片”。
   - 选中图片后：通过 `ivPreview.setImageURI(uri)` 渲染选中图片（`centerCrop` 裁剪适配圆角卡片），隐藏占位文字，并将底部按钮文案更新为“重新选择”。
   - 取消选择时：回调 `uri == null`，通过 `Toast` 提示“未选择任何图片”。

#### 扩展与健壮性优化
1. **配置变更状态持久化**：重写 `onSaveInstanceState()` 保存当前已选图片的 `Uri` 字符串，在 `onCreate()` 中自动恢复预览图与按钮文案，避免屏幕旋转或系统重建 Activity 后预览状态丢失。
2. **启动异常保护**：对 `pickMedia.launch(request)` 增加 `ActivityNotFoundException` 异常捕获，在极端精简设备上缺少系统照片选择器时给出友好 Toast 提示而不崩溃。

<div align="center">
  <img src="./screenshots/photo_picker_init.png" width="240" alt="初始状态" />
  <img src="./screenshots/photo_picker_sheet.png" width="240" alt="系统照片选择器" />
  <img src="./screenshots/photo_picker_selected.png" width="240" alt="选中图片预览" />
</div>

---

### 实验二：Intent 工具箱（隐式 Intent）

**实现文件**：[IntentToolboxActivity.java](app/src/main/java/org/fjnu/androidintent/IntentToolboxActivity.java) / [activity_intent_toolbox.xml](app/src/main/res/layout/activity_intent_toolbox.xml)

#### 基本功能
通过构造包含特定 `Action`、`Data (Uri)`、`MIME Type` 与 `Extra` 的**隐式 Intent**，交由 Android 系统解析并唤起对应系统或第三方应用，完整覆盖 7 类常用跨应用交互：

| 功能项 | Intent Action | Data / Type | 关键 Extra / 说明 |
| :--- | :--- | :--- | :--- |
| **打开网页** | `Intent.ACTION_VIEW` | `https://www.fjnu.edu.cn` | 唤起默认浏览器访问指定网址 |
| **打开拨号界面** | `Intent.ACTION_DIAL` | `tel:10086` | 仅预填号码不直接拨打，无需 `CALL_PHONE` 权限 |
| **编辑短信** | `Intent.ACTION_SENDTO` | `smsto:10086` | `sms_body` 预填测试短信内容，交由用户确认发送 |
| **打开地图** | `Intent.ACTION_VIEW` | `geo:0,0?q=<encoded>` | 使用 `Uri.encode("福建师范大学旗山校区")` 对中文地址编码 |
| **编辑邮件** | `Intent.ACTION_SENDTO` | `mailto:` | 通过 `EXTRA_EMAIL`、`EXTRA_SUBJECT`、`EXTRA_TEXT` 预填邮件要素 |
| **分享文本** | `Intent.ACTION_SEND` | `text/plain` | 使用 `Intent.createChooser()` 弹出系统分享选择器 |
| **打开系统设置** | `Settings.ACTION_SETTINGS` | — | 直接跳转至设备系统设置主界面 |

#### 扩展与健壮性优化
1. **统一安全启动封装**：抽象出 `launchSafely(Intent intent, String errorMessage)` 方法，统一捕获 `ActivityNotFoundException`；当测试设备未安装对应目标应用（如未配置邮件客户端或地图应用）时，以 Toast 提示具体缺失原因，保证应用零崩溃。
2. **安全权限设计**：拨号与短信分别采用 `ACTION_DIAL` 与 `ACTION_SENDTO`，由系统应用接管并等待用户手动确认，避免过度申请危险权限。
3. **屏幕适配**：工具箱主体采用 `ScrollView` 包裹，确保在较小分辨率或横屏环境下所有按钮均可完整滚动点击。

<div align="center">
  <img src="./screenshots/toolbox_main.png" width="190" alt="Intent工具箱" />
  <img src="./screenshots/toolbox_web.png" width="190" alt="打开网页" />
  <img src="./screenshots/toolbox_dialer.png" width="190" alt="打开拨号界面" />
  <img src="./screenshots/toolbox_sms.png" width="190" alt="编辑短信" />
</div>
<br/>
<div align="center">
  <img src="./screenshots/toolbox_map.png" width="190" alt="打开地图" />
  <img src="./screenshots/toolbox_email.png" width="190" alt="编辑邮件" />
  <img src="./screenshots/toolbox_share.png" width="190" alt="分享文本" />
  <img src="./screenshots/toolbox_settings.png" width="190" alt="打开系统设置" />
</div>

---

## 🌟 界面与工程规范亮点

1. **沉浸式全屏适配（Edge-to-Edge）**：三个 Activity 均调用 `EdgeToEdge.enable(this)`，并通过 `ViewCompat.setOnApplyWindowInsetsListener` 动态获取 `WindowInsetsCompat.Type.systemBars()` 边距并应用到根容器，确保顶部标题栏与底部按钮不被系统状态栏/手势导航栏遮挡。
2. **统一视觉设计**：使用 Material 3 组件（`MaterialButton`、`MaterialCardView`）与统一青绿色主题色（`#00796B`），界面层级简洁直观。
3. **组件安全声明**：在 [AndroidManifest.xml](app/src/main/AndroidManifest.xml) 中仅对入口 `MainActivity` 声明 `android:exported="true"`，其余内部页面均设为 `android:exported="false"`，符合 Android 12+ 安全要求。

---

## 📂 项目结构

```text
Android-Exp04-Intent/
├── app/src/main/
│   ├── AndroidManifest.xml                      # 组件声明与启动入口配置
│   ├── java/org/fjnu/androidintent/
│   │   ├── MainActivity.java                    # 主导航（显式 Intent 路由）
│   │   ├── PhotoPickerActivity.java             # 实验一：Photo Picker 图片选择与状态保持
│   │   └── IntentToolboxActivity.java           # 实验二：7 类隐式 Intent 工具箱与容错封装
│   └── res/
│       ├── layout/
│       │   ├── activity_main.xml                # 主导航界面布局
│       │   ├── activity_photo_picker.xml        # 图片选择与圆角预览卡片布局
│       │   └── activity_intent_toolbox.xml      # 可滚动 Intent 工具箱布局
│       └── values/
│           ├── colors.xml                       # 主题与背景色定义
│           ├── strings.xml                      # 应用名称等字符串资源
│           └── themes.xml                       # Material 3 主题样式
├── screenshots/                                 # Pixel 9 (API 37) 模拟器实测截图
└── README.md
```

---

## ▶️ 运行与编译方式

1. 使用 **Android Studio** 打开 `Android-Exp04-Intent` 目录，等待 Gradle 同步完成；
2. 点击顶部 **Run ▶** 选择模拟器（如 Pixel 9 / API 37）或真机运行；
3. 或在命令行执行 `.\gradlew.bat assembleDebug` 编译生成 Debug APK。

---

## ✅ 模拟器实测验证记录（Pixel 9 / API 37）

| 模块 | 验证项 | 结果 |
| :--- | :--- | :---: |
| 主导航 | 显式 Intent 正常跳转至实验一与实验二页面 | ✅ |
| 实验一（Photo Picker） | 拉起系统照片选择器 / 选中图片回显预览 / 按钮更新为“重新选择” / 旋转状态保持 | ✅ |
| 实验二（Intent 工具箱） | 网页 / 拨号 / 短信 / 地图 / 邮件 / 系统分享 / 系统设置 7 项隐式 Intent 全流程跳转与容错 | ✅ |
| 编译构建 | `.\gradlew.bat assembleDebug` 零错误通过 | ✅ |
