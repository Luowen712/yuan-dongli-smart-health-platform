# 项目长期记忆 · 元动力智能健康平台

## 已确认的设计方向

### App 图标（当前共识）
- **风格基调**：健康青绿简约风（对齐 Modern Minimal 主题）
- **核心符号**：运动康复人形（跑者 / 伸展 / 行走）
- **品牌渐变色**：#14B8A6（青绿）→ #1A73E8（蓝）
- **表现手法**：渐变柔和、圆角 Squircle 形、白色前景符号
- **已产出方案**：活力跑者 / 体态伸展 / 同行脉搏 / 能量环（画布文件 `714036869412999`）

## 产品定位
- Kotlin + Jetpack Compose 安卓健康平台
- 核心场景：体态自测、预约理疗、康复打卡、疼痛记录、健康报告、商城/社区
- 双主题：Modern Minimal（健康青绿，默认）/ Tech Dark（科技霓虹，可切换）
- UI 令牌：卡片圆角 16dp、按钮 12dp、8pt 间距网格、青绿→蓝渐变主色

## 设计决策记录
- 图标设计应避免过度抽象，优先使用可识别的健康/运动符号
- 中文用户市场对汉字品牌符号（如「元」字）接受度高，但本轮已确定使用人形符号
- Android 自适应图标需输出 foreground + background 分层资源
- **登录界面原则（2026-08-15 确认）**：登录页不出现"双通道/双角色/选择身份"等说明，不展示演示账号；品牌区（渐变 Logo + "元动力/科学康复 · 元气生活"）+ 输入区 + 渐变登录按钮；角色由服务端按账号自动识别（`LoginRequest.selectedRole` 可空）；康复师"门店/个体"统一为"康复师"身份，界面不区分展示
- **双端底部导航统一（2026-08-15）**：抽取公共 `FloatingNavigationBar` + `NavigationItemSpec` 到 `UiKit.kt`，用户端与康复师端共用同一组件（surface 底 + 极淡描边 + 轻阴影 + 选中态主色放大动画），保证两端视觉 100% 一致
- **康复师端 UI 与用户端一致（2026-08-15 确认）**：康复师端顶栏用 `TopAppBar(containerColor = background)` + 默认 `onSurface` 文字（避免白字白底 bug）；模块卡图标容器用 `IconContainer`（40dp primaryContainer 柔和底）；主页无弹簧入场动画、无滚动折叠动画，保持与用户端同样简洁；功能逻辑（NavHost 路由/RoleProtectedContent/数据仓库）完全保留
- **身份差异文案处理（2026-08-15 确认）**：业务层 `TherapistAccountType` 保留（功能上有差异），但 UI 层禁止展示"个体康复师/门店康复师"等区分标签；"我的"页"门店绑定"等卡片文案需中性化（去掉"独立"等暗示）
- **商城商品图组件化（2026-09-03）**：新建共享组件 `ProductImage`（`ui/screens/mall/ProductImage.kt`），商城卡/详情大图/购物车缩略图三处共用，尺寸参数化（iconSize/badgeSize）。`imageUrl` 空 → 渐变底（`bgColor` → `lerp(黑,0.24)`）+ 分类专属图标 + 磨砂圆标；`imageUrl` 非空 → Coil `AsyncImage` 裁切加载。商品类目→图标映射写在该文件私有扩展（筋膜枪=哑铃、理疗仪=闪电、贴布=绷带、泡沫轴=实心圆、弹力带=拉伸、热敷=火焰、冷敷=雪花、护具=盾牌）。评分星色统一用 `AppPalette.Star`，社区头像色用 `AppPalette.categoryColors` 按 hash 稳定取色
- **品牌色澄清（2026-09-03 确认）**：主题辅助色 `secondary` = `#0EA5E9`（天空蓝，`Theme.kt` 实际值），用户拍板保持不动；`#1A73E8`（谷歌蓝）并非主题令牌，仅出现在 App 图标渐变描述与一条 mock 头像色（`TherapistBusinessRepository.avatarHex`）中，勿再当作"统一高亮色"传播。主色 `primary` = `#14B8A6`（青绿）。
- **独立下单页（2026-09-03 落码）**：新建 `CheckoutScreen`（确认订单页），承接「立即购买」与「购物车结算」两个入口，复用同一视觉与结算清单。仓库 `MallBusinessRepository` 新增 `checkoutItems` 待结算清单（`startBuyNow`/`startCartCheckout` 填充、`createCheckoutOrder` 下单、`checkoutFromCart` 标记决定下单后是否清空购物车）。详情页「立即购买」语义修正为直接进下单页（不再"加购+跳购物车"）；购物车「结算」进下单页，移除旧地址弹窗。下单成功用 AlertDialog 弹窗反馈。
- **订单中心（2026-08-15 落码）**：`OrderListScreen`（FilterChip 状态筛选：全部/待支付/进行中/已完成/已取消）+ `OrderDetailScreen`（状态卡/商品/金额/收货/订单信息五卡）+ `Profile`「我的订单」入口 + 下单成功弹窗「查看订单」跳转。订单状态色映射：待支付→Warning、进行中→Info、已完成→Success、已取消→Danger（AppPalette）。列表可直接取消订单（待支付）/确认收货（已送达）。
- **主题运行时切换（2026-08-15 落码）**：`activeThemeStyle` 由编译期 val 改为 `mutableStateOf`+getter，`AppPalette` 同步改 getter；`ThemeManager`（SharedPreferences `yuandl_theme`）负责持久化，`MainActivity.onCreate` 同步恢复避免首帧闪烁；入口在「我的」页记录与服务列表「主题风格」（Palette 图标+选择弹窗，点选即切全应用生效）。
- **注册闭环（2026-08-15 落码）**：`AuthRepository.register()` 写入 mockAccounts 并直接返回 AuthSession；`RegisterScreen` 成功后经 `onRegisterSuccess` 回调 → `MainScreen` 里 `SessionManager.saveSession` 自动登录进主界面。注册页保留双通道（用户/康复师入驻），康复师注册默认个体身份。
- **相机运行时权限（2026-08-15 落码）**：`PostureTestScreen` 用 `rememberLauncherForActivityResult(RequestPermission)` 请求 CAMERA；未授权显示 `CameraPermissionCard` 引导卡（拒绝过一次后增加「去系统设置」按钮），授权后才进入拍摄流程。
