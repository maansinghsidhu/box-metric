# 隐私政策 — BoxMetric (`com.northfield.boxmetric`)

**生效日期：** 2026年12月27日  
**发布方：** Northfield Software LTD (Maani Singh)  
**地址：** 89 Queens Head Road, Birmingham, UK  
**支持与隐私联系邮箱：** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**托管政策网址：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. 本地优先测量与无需强制账号
BoxMetric 的核心光学校准、平面单应性计算、体积重量计算、3D 裁剪模拟器以及 CSV/JSON 导出功能均**在您的设备上 100% 本地运行**，无需创建账号或上传相机画面。

## 2. 相机与照片权限
- **相机权限 (`android.permission.CAMERA`)：** 专用于渲染 CameraX 实时包裹校准取景器以及在设备上冻结画面。
- 相机画面绝不会被录制、远程存储或与第三方广告商共享。

## 3. 可选 Pro 功能（AI 打包与云同步）
如果您选择升级到 BoxMetric Pro 并主动触发云端功能：
- **Google 登录与 Firebase Auth：** 仅当您在设置中点击 **使用谷歌账号登录** 时，才会进行绑定到您账号 (`uid`) 的可选认证。
- **云端 Firestore 同步：** 只有您保存的包裹尺寸、SKU 纸箱预设以及自定义承运商除数配置文件会同步到您的私有路径 `/users/{uid}/` 下。
- **Gemini 2.5 Flash AI 打包器：** 当您分析桌面上物品时，所选的物品描述和可选照片将发送至 Firebase AI Logic，仅用于返回结构化的纸箱推荐。

## 4. 零广告与零第三方追踪器
BoxMetric 不包含任何广告 SDK 或行为分析工具，亦不出售任何个人数据。

## 5. 数据删除与联系方式
您可以在日志中随时删除本地包裹测量记录，在设置中退出云同步，或通过发送邮件至 `maanindersinghsidhu@gmail.com` 请求删除已同步的云端记录。
