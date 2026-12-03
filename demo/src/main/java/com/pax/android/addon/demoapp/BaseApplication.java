package com.pax.android.addon.demoapp;

import android.app.Application;
import android.os.RemoteException;
import android.util.Log;
import android.widget.Toast;

import com.pax.market.android.app.sdk.BaseApiService;
import com.pax.market.android.app.sdk.StoreSdk;

public class BaseApplication extends Application {

    private static final String TAG = BaseApplication.class.getSimpleName();

    //todo make sure to replace with your own app's appKey and appSecret
    private static final String appkey = "SV425WI89ISY260DV7LI";
    private static final String appSecret = "3L73MDE15I4QHG4L479DU8IEF8F447RP64X2VS50";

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
