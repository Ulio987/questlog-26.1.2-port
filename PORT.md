# Questlog 3.6.0 · Fabric 26.1.2

这是根据用户提供的 Questlog-stonecutter.zip 制作的 Cozycraft 非官方移植。原作由 Infernal Studios 发布，Nekomaster1000 设计，SwanX1 与 Evanbones 开发。Copyright 2024 SwanX1。上游项目见 [Infernal Studios / Questlog](https://github.com/infernalstudios/Questlog)。原始 ZIP 的 SHA-256 为 AF14E4317B30D53DD75D876F5D273DB2A0FA7F72900584FC3CF02655987EFE93。

遵循 Apache License 2.0。完整许可、原始版权声明、署名和资源改动记录分别见 port/resources 下的 LICENSE、LICENSE-original.txt、NOTICE 和 PORT-CHANGES.txt。以上文件也包含在发行 JAR 内。再次分发时请保留这些文件和修改说明。

## 使用

- 只将 dist 中的 questlog-fabric-3.6.0+26.1.2.cozycraft.6.jar 放入 mods。游戏需要 Java 25、Minecraft 26.1.2、Fabric Loader 0.20.1 或更新版本、匹配的 Fabric API 和 Cloth Config 26。Mod Menu 提供可选配置入口。多人游戏需服务端和客户端都安装。
- 第 6 版 JAR 包含 Questlog 原版贴图。金木主题由 `Cozycraft Add-ons.zip` 提供，也可以单独加载 `Cozycraft-Questlog-Honey-6.zip`。两种方式任选其一。主题包括金木框、浅绿章节签、任务内页、编辑器控件和原有的背包标签底图。背包标签继续读取当前资源包的配方书按钮和成书。
- 不加载主题时使用 Questlog 原版界面。整合包中 Patcher 的中文和背包按钮贴图仍按资源包优先级生效。标题线、按钮文字位置与高光范围由 JAR 控制。
- 第 2 版修复了游戏内中文输入。任务标题、描述和章节名获得焦点时会请求启用输入法，滚动面板将组字事件转交给当前输入框。任务 ID 和物品 ID 仍遵循 Minecraft 资源标识符格式。
- 默认按左方括号键打开任务簿，也可以点击生存背包左上方的按钮。原版反引号键与此整合包的 Immersive Aircraft 按键重叠。
- 初次进世界自动创建 config/questlog/quests 与 config/questlog/chapters，并生成默认章节。默认没有任务。具有管理权限的玩家可用 /questlog edit_mode true 开启编辑，/questlog edit_mode false 关闭编辑。手工修改 JSON 后用 /questlog reload 重载。任务定义按实例共享，玩家进度保存在各自世界内。
- 内置预设保留在资源中，供编辑器选用。26.1.2 附魔组件直接使用附魔 ID 到等级的映射。示例见 port/resources/assets/questlog/presets/quests/enchanted_book_reward.json。

## 构建和隔离测试

移植源码位于 port/java，资源位于 port/resources。原始多版本项目与 Gradle 文件只供参考。Windows 下在此目录运行 py build.py，读取本机实例版本 JSON、库、Fabric API、Cloth Config、Mod Menu 及共享 Gradle 目录中的 annotations。环境变量 FABRIC_INSTANCE 可指定其他同版本实例，JAVA_HOME 指向 JDK 25。本机构建脚本使用 Python 3.14。发布包不含测试模组。

运行 py run.py 可在 build/mini 下创建独立测试世界，使用已构建的发布包和独立测试模组。结果见各运行目录内的 PASS.txt 或 FAIL.txt、console.log 和 screenshots。不要把测试模组装入正式整合包。

本工作区的输入测试可用 py test_ime.py before、py test_ime.py after 和 py test_ime.py complete 运行。需要相邻 CozyPatchSuite/testing 的隐藏窗口测试代码，完整组合还需该项目的副本及清单。旧版对照需要本地保留的第 1 版 JAR。测试经游戏键盘回调发送组字和确认字符，未自动操作 Windows 输入法候选窗。

## 移植范围

以 1.21.1 Fabric 分支为基础，更新网络、NBT、权限、渲染、输入、组件与配置接口。使用 Fabric 事件和 Minecraft 回调驱动目标，无须另装旧版 Triggers。事件注册采用显式类型，无须打包 TypeTools。Origins 是可选兼容，仅保留动态调用，尚未验证。没有对专用服务器、全部目标和多玩家同步逐项测试。

## 界面设计和来源

金木框保留连续的高光和暗面，四角用小型苔绿菱形收边。中央列表纸面和可操作区域均为 245 × 136 像素，适用于普通列表和紧凑列表。章节签提供普通、悬停和选中状态。左右标题线各自保留 18 像素的正文边距，端点和中央装饰维持原尺寸，仅延长或缩短其间的直线。15 项编辑器标签有独立的中英文翻译。原有中文文本继续由 Cozycraft Patcher 提供。

界面由 `make_journal.py` 使用 Pillow 绘制，脚本只使用自定的颜色和几何形状。交付不含 Mizuno 或 Lavendre 的原图。背包按钮在游戏运行时读取 `recipe_book/button`、`recipe_book/button_highlighted` 和 `written_book`，由玩家当前启用的资源包决定样式。按钮本身为 20 × 18 像素，书本图案为 16 × 16 像素。

## 第 5 版复现步骤

在本机项目目录依次运行以下命令。合并脚本将现有 Add-ons 和金木贴图合并到 `build/gui6-pack`，不会改动正式客户端。`theme` 存放单独的像素画，`port/resources` 只保留原版 PNG。

```powershell
py make_journal.py
py build.py
py merge_addons.py
py test_gui.py Honey
py test_gui.py Stock
py check_journal.py
```

`reports/GUI-6` 保存实机图和报告。两次测试分别用合并后的 Add-ons 和不含主题的测试环境，均使用 `CozyPatchSuite/testing/instance` 副本。核对原版贴图需要第 2 版 JAR，背包对照需要第 4 版测试图。这些外部依赖均不包含在源码包中。
