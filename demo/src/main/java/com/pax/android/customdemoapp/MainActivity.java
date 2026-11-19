package com.pax.android.customdemoapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.pax.market.android.app.sdk.custom.StoreSdkCustom;
import com.pax.market.android.app.sdk.custom.apis.dto.ApkLogDto;
import com.pax.market.api.sdk.java.base.dto.SdkObject;
import com.pax.market.api.sdk.java.base.exception.NotInitException;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * A minimal demo which shows how to integrate the upload log file function:
 * 1. Append a test log entry into the app's own log file
 * 2. Upload the log file manually via StoreSdkCustom.getInstance().fileUploader()
 *
 * The MaxStore-triggered upload flow is handled by {@link UploadLogcatService}.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = MainActivity.class.getSimpleName();

    private TextView statusTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusTextView = findViewById(R.id.tv_status);

        Button btnAppendLog = findViewById(R.id.btn_append_log);
        btnAppendLog.setOnClickListener(v -> {
            String logLine = AppLogManager.appendLog(getApplicationContext());
            updateStatus("Log appended:\n" + logLine);
        });

        Button btnUpload = findViewById(R.id.btn_upload);
        btnUpload.setOnClickListener(v -> uploadLogNow());
    }

    /**
     * Upload the whole app log file manually with the same API
     * which is used in {@link UploadLogcatService}.
     */
    private void uploadLogNow() {
        File logFile = AppLogManager.getLogFile(getApplicationContext());
        if (!logFile.exists() || logFile.length() == 0) {
            Toast.makeText(this, R.string.msg_no_log_file, Toast.LENGTH_SHORT).show();
            return;
        }

        ApkLogDto apkLogDto = new ApkLogDto();
        apkLogDto.setPackageName(getPackageName());
        apkLogDto.setTitle("AppOperationLog");
        apkLogDto.setLogFileName(logFile.getName());
        apkLogDto.setRemark(getString(R.string.app_name) + "-" + BuildConfig.VERSION_NAME);

        try {
            SdkObject sdkObject = StoreSdkCustom.getInstance().fileUploader().uploadLogFile(logFile, apkLogDto);
            String time = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
            updateStatus(time + " Upload result:\nbusinessCode = " + sdkObject.getBusinessCode()
                    + "\nmessage = " + sdkObject.getMessage());
        } catch (NotInitException e) {
            updateStatus("Upload failed, SDK not initialized: " + e.getMessage());
        } catch (Exception e) {
            updateStatus("Upload failed: " + e.getMessage());
        }
    }

    private void updateStatus(String text) {
        statusTextView.setText(text);
    }
}
