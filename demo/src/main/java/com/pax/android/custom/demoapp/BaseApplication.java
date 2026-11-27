package com.pax.android.custom.demoapp;

import android.app.Application;
import android.os.RemoteException;
import android.util.Log;
import android.widget.Toast;

import com.pax.market.android.app.sdk.BaseApiService;
import com.pax.market.android.app.sdk.StoreSdk;

public class BaseApplication extends Application {

    private static final String TAG = BaseApplication.class.getSimpleName();

    //todo make sure to replace with your own app's appKey and appSecret
    private static final String appkey = "W9NQ1OT20751VD097W55";
    private static final String appSecret = "S72A5X578Y503F9CQ44W8BYCHD84600B0XHAS30B";

    @Override
    public void onCreate() {
        super.onCreate();
        //initial the SDK
        initStoreSdk();
    }

    private void initStoreSdk() {
        //todo Init AppKey，AppSecret, make sure the appKey and appSecret is corret.
        StoreSdk.getInstance().init(getApplicationContext(), appkey, appSecret, new BaseApiService.Callback() {
            @Override
            public void initSuccess() {
                Log.i(TAG, "initSuccess.");
            }

            @Override
            public void initFailed(RemoteException e) {
                Log.i(TAG, "initFailed: " + e.getMessage());
                Toast.makeText(getApplicationContext(), "Cannot get API URL from STORE client," +
                        " Please install STORE client first.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
