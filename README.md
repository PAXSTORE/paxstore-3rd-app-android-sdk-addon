# PAXSTORE 3rd App Android SDK Custom

This is a standalone SDK extracted from [paxstore-3rd-app-android-sdk-ext](https://github.com/PAXSTORE/paxstore-3rd-app-android-sdk-ext), which **only** provides the **Upload Log File** function. It is maintained in this private repository for internal customers.

> **Note:** This is a private repository for internal use only. Please do not publish it to any public maven repository.

## Features

1. [Upload Log File](docs/UploadLogFileApi.md)

## Requirements
**Android SDK version**
>SDK 19 or higher, depending on the terminal's paydroid version.

**Gradle's and Gradle plugin's version**
>Gradle version 4.1 or higher
>Gradle plugin version 3.0.0+ or higher

**PAXSTORE Android Sdk needed**

Add the dependency

```
    implementation 'com.whatspos.sdk:paxstore-3rd-app-android-sdk:11.0.0'
    implementation 'com.whatspos.sdk:paxstore-3rd-app-android-sdk-custom:11.0.0'
```

> For internal distribution, you can also send the AAR built from this repository directly to customers:
> `sdk/build/outputs/aar/sdk-release.aar`

## Permissions
PAXSTORE Android SDK need the following permissions, please add them in AndroidManifest.xml.

`<uses-permission android:name="android.permission.INTERNET" />`<br>
`<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />`<br>
`<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />`<br>

## ProGuard
If you are using [ProGuard](https://www.guardsquare.com/en/products/proguard/manual) in your project add the following lines to your configuration:

Please check the [proguard-rules.pro](sdk/proguard-rules.pro) of the sdk module.

## Set Up

### Step 1: Get Application Key and Secret
Create a new app in PAXSTORE, and get **AppKey** and **AppSecret** from app detail page in developer center.

### Step 2: Initialization
Configuring the application element, edit AndroidManifest.xml, it will have an application element. You need to configure the android:name attribute to point to your Application class (put the full name with package if the application class package is not the same as manifest root element declared package)

    <application
        android:name=".BaseApplication"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:theme="@style/AppTheme">

Initializing AppKey,AppSecret and SN
>Please note, make sure you have put your own app's AppKey and AppSecret correctly

    public class BaseApplication extends Application {

        private static final String TAG = BaseApplication.class.getSimpleName();

        //todo make sure to replace with your own app's AppKey and AppSecret
        private String appkey = "Your APPKEY";
        private String appSecret = "Your APPSECRET";

        @Override
        public void onCreate() {
            super.onCreate();
            initStoreSdk();
        }

        private void initStoreSdk() {
           //todo Init AppKey，AppSecret, make sure the appKey and appSecret is corret.
            StoreSdk.getInstance().init(getApplicationContext(), appkey, appSecret, new BaseApiService.Callback() {
                @Override
                public void initSuccess() {
                   //TODO Do your business here
                }

                @Override
                public void initFailed(RemoteException e) {
                   //TODO Do failed logic here
                    Toast.makeText(getApplicationContext(), "Cannot get API URL from STORE client, Please install STORE client first.", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

### Step 3: Upload Log File
Please refer to the [Upload Log File](docs/UploadLogFileApi.md) integration guide, which contains:

- the `Third_Logcat` meta-data flag which makes MaxStore recognize your application
- the application-side `UploadLogcatService` declaration which receives the upload command from the SDK
- the `uploadLogFile` API definition and error codes

## Migrating from paxstore-3rd-app-android-sdk-ext

If your application already integrated the ext SDK and only needs the Upload Log File function, replace the ext dependency with this custom SDK and update the package name:

| Item | ext SDK | custom SDK |
| ---- | ------- | ---------- |
| Dependency | `com.whatspos.sdk:paxstore-3rd-app-android-sdk-ext` | `com.whatspos.sdk:paxstore-3rd-app-android-sdk-custom` |
| Entry class | `com.pax.market.android.app.sdk.ext.StoreSdkExtention` | `com.pax.market.android.app.sdk.custom.StoreSdkCustom` |
| Upload API | `com.pax.market.android.app.sdk.ext.apis.FileUploader` | `com.pax.market.android.app.sdk.custom.apis.FileUploader` |
| DTO | `com.pax.market.android.app.sdk.ext.apis.dto.ApkLogDto` | `com.pax.market.android.app.sdk.custom.apis.dto.ApkLogDto` |
| Constants | `com.pax.market.android.app.sdk.ext.CommonConstants` | `com.pax.market.android.app.sdk.custom.CommonConstants` |

The Action strings (`com.sdk.ext.service.ACTION_TO_DO_UPLOAD_LOGCAT`), the intent extras (`THIRD_LOGCAT_BEGIN_DATE` / `THIRD_LOGCAT_END_DATE`) and the `Third_Logcat` meta-data are **unchanged**, so the MaxStore platform side needs no modification.

> **Important:** do NOT keep both the ext SDK and this custom SDK in the same application, they declare the same MaxStore-recognized components and would conflict.

## Demo

The `demo` module is a minimal application which shows the full integration:

- `BaseApplication`: SDK initialization
- `UploadLogcatService`: the application-side service triggered by MaxStore, collects the app's own log entries in the given date range and uploads them
- `AppLogManager`: a simple demo implementation of the app's own log collection (each line begins with `yyyy-MM-dd HH:mm:ss`), which you can replace with your own log implementation
- `MainActivity`: append a test log and upload manually

Build and install the demo:

    ./gradlew :demo:assembleDebug

## Publishing (internal)

Release builds publish artifacts to `sdk/build/staging-deploy`:

    ./gradlew :sdk:publish

Snapshot versions (e.g. `1.0.1-SNAPSHOT`) are uploaded to the sonatype snapshots repository configured in `local.properties`.

## FAQ

#### 1. How to resolve dependencies conflict?

When dependencies conflict occur, the error message may like below:

    Program type already present: xxx.xxx.xxx

**Solution:**

You can use **exclude()** method to exclude the conflict dependencies by **group** or **module** or **both**.

e.g. To exclude 'com.google.code.gson:gson:2.8.5' in SDK, you can use below:

    implementation ('com.whatspos.sdk:paxstore-3rd-app-android-sdk-custom:x.xx.xx'){
        exclude group: 'com.google.code.gson', module: 'gson'
    }

#### 2. How to resolve attribute conflict?

When attribute conflict occur, the error message may like below:

    Manifest merger failed : Attribute application@allowBackup value=(false) from
    AndroidManifest.xml...
    is also present at [com.whatspos.sdk:paxstore-3rd-app-android-sdk:x.xx.xx]
    AndroidManifest.xml...
    Suggestion: add 'tools:replace="android:allowBackup"' to <application> element
    at AndroidManifest.xml:..

**Solution:**

Add **xmlns:tools="http\://<span></span>schemas.android.com/tools"** in your manifest header

       <manifest xmlns:android="http://schemas.android.com/apk/res/android"
            package="com.yourpackage"
            xmlns:tools="http://schemas.android.com/tools">

Add **tools:replace = "the confilct attribute"** to your application tag:

        <application
            ...
            tools:replace="allowBackup"/>


More questions, please refer to [FAQ](https://github.com/PAXSTORE/paxstore-3rd-app-android-sdk/wiki/FAQ)

## License

See the [Apache 2.0 license](LICENSE) file for details.

    Copyright © 2019 Shenzhen PAX Technology Co., Ltd. All Rights Reserved.

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at following link.

         http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
