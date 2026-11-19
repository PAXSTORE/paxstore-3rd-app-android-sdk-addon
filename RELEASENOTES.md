# android-sdk-custom release notes

### v1.0.0
1. 从 paxstore-3rd-app-android-sdk-ext 独立出 Upload Log File（第三方应用日志上送）功能，作为面向内部客户的独立 SDK 私有仓库维护
2. 包名由 com.pax.market.android.app.sdk.ext 调整为 com.pax.market.android.app.sdk.custom
3. SDK 入口类为 StoreSdkCustom，仅提供 fileUploader() 日志上送 API
4. 与 MaxStore 交互的 Action、Extra Key、meta-data（Third_Logcat）保持与 ext SDK 一致，平台侧无需任何改动
