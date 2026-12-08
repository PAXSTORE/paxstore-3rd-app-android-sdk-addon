package com.pax.market.android.app.sdk.addon;

import static com.pax.market.android.app.sdk.addon.CommonConstants.ACTION_NOTIFY_UPLOAD_LOGCAT;

import android.app.IntentService;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.pax.market.android.app.sdk.util.NotificationUtils;

public class ThirdPartyLogcatService extends IntentService {
    private static final String TAG = ThirdPartyLogcatService.class.getSimpleName();

    /**
     * Creates an IntentService.  Invoked by your subclass's constructor.
     *
     * @param name Used to name the worker thread, important only for debugging.
     */
    public ThirdPartyLogcatService(String name) {
        super(name);
    }

    public ThirdPartyLogcatService() {
        super(TAG);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        NotificationUtils.showForeGround(this, "ThirdPartyLogcat Service", NotificationUtils.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    protected void onHandleIntent(Intent intent) {
        if (intent == null) {
            return;
        }
        Log.i("ThirdPartyLogcatService", "intent received ");
        String beginDate = intent.getStringExtra(CommonConstants.THIRD_PARTY_LOGCAT_BEGIN_DATE);
        String endDate = intent.getStringExtra(CommonConstants.THIRD_PARTY_LOGCAT_END_DATE);
        Intent startIntent = new Intent(ACTION_NOTIFY_UPLOAD_LOGCAT);
            startIntent.setPackage(getPackageName());
            startIntent.addCategory(getPackageName());
            if (beginDate != null) {
                startIntent.putExtra(CommonConstants.THIRD_PARTY_LOGCAT_BEGIN_DATE, beginDate);
            }
            if (endDate != null) {
                startIntent.putExtra(CommonConstants.THIRD_PARTY_LOGCAT_END_DATE, endDate);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(startIntent);
            } else {
                startService(startIntent);
            }

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.i("ThirdPartyLogcatService", "onDestroy ... ");
    }
}
