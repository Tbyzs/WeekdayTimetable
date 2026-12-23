# 一周课表 1.3.1 联调记录

Android 模块已使用本地原调试证书签名。APK 及 UPK 使用不同的打包流程。本目录提供 UPK 输入源文件，未生成或签署 UPK。

1. 在 Windows Pantanal DevStudio 创建有宿主流体云工程。将 src 下文件按路径合入工程，保留 IDE 生成的工程文件。服务名 LessonCountdown，url 为 com.example.weekdaytimetable.lesson。
2. 在 src/config.json 填入 OPPO 分配的 identifier.id、intent.action、intent.domain。保持宿主包名 com.example.weekdaytimetable，Provider 为 com.example.weekdaytimetable.LessonProvider，最低宿主版本 4。预览示例数据为 25 分钟、高等数学、A栋 302、08:00。
3. 在 app/src/main/assets/lesson.json 填写对应授权服务的 service_id、intent_id、policy_name、event、eventCode。当前映射适用协议 20104，其他协议需依平台文档修改 LessonCloud.kt。将授权码写入本机用户 Gradle 属性 OPPO_LESSON_AUTH，避免写入源码。重新执行 gradlew.bat assembleDebug testDebugUnitTest。
4. 按 OPPO 指南在 IDE 中预览、构建、签署 UPK 并发布到调试服务库。连接已授权的真机，在手机启用通知及准时提醒。新增 26 分钟后开始的课程，检查 25 分钟出卡、24 分钟刷新、展开信息、息屏恢复、删课及上课退出。确认 Android 通知与专属通道有无重复。后台进程被回收时分钟刷新尚需真机验证。

官方教程 https://open.oppomobile.com/documentation/page/info?id=12639
