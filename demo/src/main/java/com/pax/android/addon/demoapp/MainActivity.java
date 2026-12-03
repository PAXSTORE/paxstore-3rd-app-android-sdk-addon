package com.pax.android.addon.demoapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.pax.market.android.app.sdk.addon.StoreSdkAddon;
import com.pax.market.android.app.sdk.addon.apis.dto.ApkLogDto;
import com.pax.market.api.sdk.java.base.dto.SdkObject;
import com.pax.market.api.sdk.java.base.exception.NotInitException;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * A minimal demo which shows how to integrate the upload log file function:
 * 1. Append a test log entry into the app's own log file
 * 2. Upload the log file manually via StoreSdkAddon.getInstance().fileUploader()
 *
 * The MaxStore-triggered upload flow is handled by {@link UploadLogcatService}.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = MainActivity.class.getSimpleName();
    private static final String DEFAULT_TITLE = "AppOperationLog";

    private TextView statusTextView;
    private Button btnUpload;
    // Editable input boxes for the ApkLogDto fields, pre-filled with the default values
    private EditText etTitle;
    private EditText etLogFileName;
    private EditText etRemark;
    // uploadLogFile() is a synchronous network API, it must not run on the main thread
    private final ExecutorService uploadExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusTextView = findViewById(R.id.tv_status);

        etTitle = findViewById(R.id.et_title);
        etTitle.setText(DEFAULT_TITLE);
        etLogFileName = findViewById(R.id.et_log_file_name);
        etLogFileName.setText(AppLogManager.getLogFile(getApplicationContext()).getName());
        etRemark = findViewById(R.id.et_remark);
        etRemark.setText(getString(R.string.app_name) + "-" + BuildConfig.VERSION_NAME);

        Button btnAppendLog = findViewById(R.id.btn_append_log);
        btnAppendLog.setOnClickListener(v -> {
            String logLine = AppLogManager.appendLog(getApplicationContext());
            updateStatus("Log appended:\n" + logLine);
        });

        btnUpload = findViewById(R.id.btn_upload);
        btnUpload.setOnClickListener(v -> uploadLogNow());
    }

    /**
     * Upload the whole app log file manually with the same API
     * which is used in {@link UploadLogcatService}.
     *
     * Note: uploadLogFile() performs a synchronous HTTP request (file size up to 100MB),
     * so it must run on a background thread instead of the main thread.
     */
    private void uploadLogNow() {
        final File logFile = AppLogManager.getLogFile(getApplicationContext());
        if (!logFile.exists() || logFile.length() == 0) {
            Toast.makeText(this, R.string.msg_no_log_file, Toast.LENGTH_SHORT).show();
            return;
        }

        // Read the values from the input boxes,
        // fall back to the defaults if the user cleared them
        String title = etTitle.getText().toString().trim();
        String logFileName = etLogFileName.getText().toString().trim();
        String remark = etRemark.getText().toString().trim();

        final ApkLogDto apkLogDto = new ApkLogDto();
        apkLogDto.setPackageName(getPackageName());
        apkLogDto.setTitle(title.isEmpty() ? DEFAULT_TITLE : title);
        apkLogDto.setLogFileName(logFileName.isEmpty() ? logFile.getName() : logFileName);
        apkLogDto.setRemark(remark.isEmpty() ? getString(R.string.app_name) + "-" + BuildConfig.VERSION_NAME : remark);

        btnUpload.setEnabled(false);
        updateStatus("Uploading...");

        uploadExecutor.execute(() -> {
            String result;
            try {
                SdkObject sdkObject = StoreSdkAddon.getInstance().fileUploader().uploadLogFile(logFile, apkLogDto);
                String time = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
                result = time + " Upload result:\nbusinessCode = " + sdkObject.getBusinessCode()
                        + "\nmessage = " + sdkObject.getMessage();
            } catch (NotInitException e) {
                result = "Upload failed, SDK not initialized: " + e.getMessage();
            } catch (Exception e) {
                result = "Upload failed: " + e.getMessage();
            }
            final String finalResult = result;
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) {
                    return;
                }
                btnUpload.setEnabled(true);
                updateStatus(finalResult);
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        uploadExecutor.shutdownNow();
    }

    private void updateStatus(String text) {
        statusTextView.setText(text);
    }
}
