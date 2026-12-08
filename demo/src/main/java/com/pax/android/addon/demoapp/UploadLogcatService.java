package com.pax.android.addon.demoapp;

import android.app.IntentService;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.pax.market.android.app.sdk.addon.CommonConstants;
import com.pax.market.android.app.sdk.addon.StoreSdkAddon;
import com.pax.market.android.app.sdk.addon.apis.dto.ApkLogDto;
import com.pax.market.android.app.sdk.util.NotificationUtils;
import com.pax.market.api.sdk.java.base.dto.SdkObject;
import com.pax.market.api.sdk.java.base.exception.NotInitException;

import java.io.File;

/**
 * The service which receives the upload command forwarded by ThirdPartyLogcatService
 * (action: com.pax.market.android.app.sdk.addon.service.ACTION_NOTIFY_UPLOAD_LOGCAT) and uploads
 * the app log file to MaxStore.
 */
public class UploadLogcatService extends IntentService {
    private static final String TAG = "UploadLogcatService";

    public UploadLogcatService() {
        super("UploadLogcatService");
    }


    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        NotificationUtils.showForeGround(this, "UploadLogcat Work", NotificationUtils.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        Log.d(TAG, "UploadLogcatService: start ...");
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    protected void onHandleIntent(@Nullable Intent intent) {
        Log.w(TAG, "UploadLogcatService get intent +++");
        String beginDate = null;
        String endDate = null;
        if (intent != null) {
            beginDate = intent.getStringExtra(CommonConstants.THIRD_PARTY_LOGCAT_BEGIN_DATE);
            endDate = intent.getStringExtra(CommonConstants.THIRD_PARTY_LOGCAT_END_DATE);
            String dateRange = (beginDate != null ? beginDate : "null") + " to " + (endDate != null ? endDate : "null");
            Log.w(TAG, "UploadLogcatService Date range: " + dateRange);
        }

        try {
            // Collect the app's own log entries in the date range
            // (beginDate/endDate are "yyyy-MM-dd", inclusive on both sides)
            File uploadFile = AppLogManager.createFilteredLogCopy(getApplicationContext(), beginDate, endDate);

            if (uploadFile == null) {
                // createFilteredLogCopy returns null only on IO failure;
                // a "no data" file is returned when the date range has no log entries
                Log.w(TAG, "Failed to create the filtered log copy, skip upload");
                showToast(getString(R.string.msg_prepare_log_failed));
                return;
            }
            Log.w(TAG, "Upload file: " + uploadFile.getAbsolutePath());

            ApkLogDto apkLogDto = new ApkLogDto();
            apkLogDto.setTitle("AppOperationLog");
            apkLogDto.setPackageName(getPackageName());
            apkLogDto.setLogFileName(uploadFile.getName());
            apkLogDto.setRemark(getString(R.string.app_name) + "-" + BuildConfig.VERSION_NAME);

            SdkObject sdkObject = StoreSdkAddon.getInstance().fileUploader().uploadLogFile(uploadFile, apkLogDto);
            Log.w(TAG, "Upload result: " + sdkObject);
            showToast(sdkObject.toString());

            // Delete the filtered copy file after upload
            AppLogManager.deleteFilteredLogCopy(getApplicationContext());
            Log.w(TAG, "Filtered log copy deleted after upload");
        } catch (NotInitException e) {
            Log.e(TAG, "SDK not initialized: " + e);
            showToast("Upload failed: " + e.getMessage());
            AppLogManager.deleteFilteredLogCopy(getApplicationContext());
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error during upload: " + e);
            showToast("Upload failed: " + e.getMessage());
            AppLogManager.deleteFilteredLogCopy(getApplicationContext());
        }
    }

    private void showToast(String message) {
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show()
        );
    }

}
