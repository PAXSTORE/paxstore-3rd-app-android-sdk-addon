# android-sdk-addon release notes

### v1.0.0
1. 提供独立的 Upload Log File（第三方应用日志上送）功能
2. 包名为 com.pax.market.android.app.sdk.addon
3. SDK 入口类为 StoreSdkAddon，仅提供 fileUploader() 日志上送 API
4. 与 MaxStore 交互的 Action、Extra Key、meta-data（Third_Logcat）保持不变，平台侧无需任何改动
