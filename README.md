# 一周课表 · WeekdayTimetable

用 Kotlin、Jetpack Compose 和 Room 编写的 Android 工作日课表。课程保存在本机，可按星期查看课程、教室及上下课时间。

## 课前提醒

点击首页右上角的齿轮，开启「课前倒计时」，允许通知和准时提醒。下一节课开始前 25 分钟，通知会显示剩余分钟数、课程名、教室和上课时间。系统可能显示下一次闹钟。

在支持实时活动的 ColorOS 17 手机上，允许「流体云 → 显示实时活动」后可显示顶部胶囊。默认版本使用 Android Live Updates。实际效果受设备、通知权限及后台策略影响。进程被清理后可能漏提醒。

## 本地构建

使用 JDK 17、Android SDK 36 和项目内的 Gradle Wrapper。最低支持 Android 8.0。

~~~sh
./gradlew testDebugUnitTest assembleDebug
~~~

Windows 请运行 gradlew.bat testDebugUnitTest assembleDebug。安装包位于 app/build/outputs/apk/debug/app-debug.apk。

## 可选的 OPPO 专属通道

默认构建无需厂商 SDK。若已获得 OPPO 授权，从 [官方接入指南](https://open.oppomobile.com/documentation/page/info?id=12719) 获取 Lite 3.0.7，放在 app/libs/seedling-support-lite-3.0.7.aar，构建时加 -PwithSeedling=true。参见 [卡片配置说明](pantanal/README.md)。此通道仍需服务 ID、意图配置及 UPK 发布，尚未完成端到端验证。请勿提交授权码或签名密钥。

## 许可证

项目代码使用 [MIT](LICENSE)。第三方依赖按各自许可证分发。
