# Upload Log File Integration

By integrating this method, you can upload log files to MaxStore.

### 1: **Check the appKey and appSecret that are the same with the web, and check again, and again, three times should be fine.**

### 2: Initialization of Sdk

Refer to the [SetUp](../README.md#set-up)

### 3: Upload Log File API

**You need to add this flag in AndroidManifest.xml so that MaxStore can recognize this application and send log file**

```
	<meta-data
        android:name="Third_Logcat"
        android:value="true"/>
```

**If you need to receive notifications from the MaxStore backend, you need to register the following service**

```
	<service android:name=".UploadLogcatService"
            android:foregroundServiceType="dataSync"
            android:exported="false">
            <intent-filter>
                <action android:name="com.pax.market.android.app.sdk.addon.service.ACTION_NOTIFY_UPLOAD_LOGCAT"/>
                <category android:name="${applicationId}"/>
            </intent-filter>
        </service>
```

> The SDK manifest already declares the internal `ThirdPartyLogcatService`
> (`com.pax.market.android.app.sdk.addon.ThirdPartyLogcatService`), which receives the command
> from MaxStore (action `com.pax.market.service.ACTION_TO_NOTIFY_THIRD_APP_LOGCAT`) and
> forwards it to the service above with the date range extras. You do not need to declare
> it in your own manifest, it is merged automatically. It runs as a foreground service
> (`dataSync` type) and shows a notification while working, so the app must hold the
> `android.permission.FOREGROUND_SERVICE` and `android.permission.FOREGROUND_SERVICE_DATA_SYNC`
> permissions (the SDK manifest already declares both, they are merged automatically).

> **Note:** No custom permission is required to trigger the log upload flow. MaxStore can
> invoke the internal service directly, and the SDK does not declare any custom permission.

#### How the Log File is Generated

**The SDK does NOT collect or generate log files.** It only forwards the command from MaxStore
and provides the upload channel. The complete workflow is:

```
MaxStore (upload command)
    → ThirdPartyLogcatService (SDK, forwards with the date range)
        → your own service (receives ACTION_NOTIFY_UPLOAD_LOGCAT)
            → your application generates the log file for the given date range
                → FileUploader.uploadLogFile (SDK, validates and uploads the File you pass in)
```

**Your application is responsible for generating the log file itself** according to the
received date range, then passing the `File` object to `uploadLogFile`. The demo app shows a
reference implementation: `AppLogManager.createFilteredLogCopy(context, beginDate, endDate)`
filters the app's own log entries within the date range (`yyyy-MM-dd`, inclusive on both
sides) and creates a copy file ready for upload.

> **Note:** The demo implementation above is just an example. It is recommended that the
> uploaded file be kept as small as possible: compress your logs into a zip archive before
> uploading, and keep the archive within 5MB for the best performance. If the file is too
> large, the upload may time out; in that case, increase the connection timeouts with
> `setConnectTimeout`, `setReadTimeout` and `setWriteTimeout` (see the timeout example in
> the `FileUploader` section below).

#### Intent Extras

When MaxStore triggers the upload log service, the Intent carries the following extra parameters:

| Extra Key                  | Type   | Description                              | Format       |
| -------------------------- | ------ | ---------------------------------------- | ------------ |
| THIRD_LOGCAT_BEGIN_DATE    | String | The begin date of the log collection     | `yyyy-MM-dd` (e.g. `2026-07-28`) |
| THIRD_LOGCAT_END_DATE      | String | The end date of the log collection       | `yyyy-MM-dd` (e.g. `2026-07-28`) |

> **Note:** The extra keys above are the values of the constants
> `CommonConstants.THIRD_PARTY_LOGCAT_BEGIN_DATE` and `CommonConstants.THIRD_PARTY_LOGCAT_END_DATE`
> defined in `com.pax.market.android.app.sdk.addon.CommonConstants`. The date values follow the
> `yyyy-MM-dd` format (inclusive on both sides), for example `2026-07-28`. Use the constants
> instead of the raw string literals when reading the extras.

com.pax.market.android.app.sdk.addon.apis.FileUploader extends BaseApi

### 1. The Constructor of FileUploader

```
    public FileUploader(String baseUrl, String appKey, String appSecret, String terminalSN) {
        super(baseUrl, appKey, appSecret, terminalSN);
    }
```

### 2. Constructor parameters description

| Parameter  | Type   | Description     |
| ---------- | ------ | --------------- |
| baseUrl    | String | The base url    |
| appKey     | String | The app key     |
| appSecret  | String | The app secret  |
| terminalSN | String | The terminal SN |

Usually you do not create the `FileUploader` by yourself, just get it from the SDK entry class
`com.pax.market.android.app.sdk.addon.StoreSdkAddon` (which is initialized together with `StoreSdk`).
Note that `fileUploader()` throws `com.pax.market.api.sdk.java.base.exception.NotInitException`
if the SDK has not been initialized (`terminalSn` is missing):

```
    SdkObject sdkObject = StoreSdkAddon.getInstance().fileUploader().uploadLogFile(file, apkLogDto);
```

The `FileUploader` also supports custom timeouts (default 30s), which are recommended to be
increased for large file uploads:

```
    FileUploader uploader = StoreSdkAddon.getInstance().fileUploader();
    uploader.setConnectTimeout(60000);
    uploader.setReadTimeout(60000);
    uploader.setWriteTimeout(60000);
```

#### 3. Upload Log File API

```
public SdkObject uploadLogFile(File file, ApkLogDto apkLogDto)
```

> **Important:** `uploadLogFile` is a **synchronous** API which performs a blocking HTTP
> request (the file size can be up to 100MB). Do **not** call it on the main thread,
> otherwise it throws `NetworkOnMainThreadException` and may cause an ANR. Run it in a
> background thread (e.g. `Thread`, `Executors.newSingleThreadExecutor()`, or an
> `IntentService` like `UploadLogcatService`) and post the result back to the main
> thread afterwards.

| Parameter | Type      | Description                                           |
| --------- | --------- | ----------------------------------------------------- |
| file      | File      | The log file to be uploaded, generated by your application (see "How the Log File is Generated" above) |
| apkLogDto | ApkLogDto | com.pax.market.android.app.sdk.addon.apis.dto.ApkLogDto |

**com.pax.market.api.sdk.java.base.dto.SdkObject**

The base object

| Property     | Type   | Description                              |
| ------------ | ------ | ---------------------------------------- |
| businessCode | int    | The result code, the default value is -1 |
| message      | String | The result message                       |

**com.pax.market.android.app.sdk.addon.apis.dto.ApkLogDto**

The ApkLogDto

| Property    | Type   | Description                                  |
| ----------- | ------ | -------------------------------------------- |
| packageName | String | The package name of the uploaded application |
| title       | String | Title of the file content                    |
| logFileName | String | The name of the uploaded file                |
| remark      | String | Remark information           |

#### 4. Error Codes

The `uploadLogFile` method validates the input parameters before uploading. The following error codes may be returned:

| businessCode | message                                                          | Description                                      |
| ------------ |------------------------------------------------------------------| ------------------------------------------------ |
| 0            | -                                                                | Upload succeeded                                 |
| 10400        | The uploaded file content is empty                               | The file does not exist or the file size is 0    |
| 10401        | Invalid parameter: file or apkLogDto is null                     | The file or apkLogDto parameter is null          |
| 16121        | The uploaded file is too large, the size limit is 100MB          | The file size exceeds the 100MB limit            |
| 16122        | The remark length exceeds the maximum limit of 255 characters    | The remark length exceeds 255 characters         |
