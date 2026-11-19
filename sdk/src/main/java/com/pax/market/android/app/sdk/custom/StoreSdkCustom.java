package com.pax.market.android.app.sdk.custom;

import com.pax.market.android.app.sdk.BaseApiService;
import com.pax.market.android.app.sdk.StoreSdk;
import com.pax.market.android.app.sdk.custom.apis.FileUploader;
import com.pax.market.api.sdk.java.base.exception.NotInitException;

/**
 * The entry of the custom SDK for internal customers,
 * which only provides the upload log file function.
 */
public class StoreSdkCustom extends StoreSdk {


    private static volatile StoreSdkCustom instance;

    private FileUploader fileUploader;


    public StoreSdkCustom() {
        StoreSdk.getInstance().acquireSemaphore();
        this.context = StoreSdk.getInstance().context;
        this.url = StoreSdk.getInstance().url;
        this.appKey = StoreSdk.getInstance().appKey;
        this.appSecret = StoreSdk.getInstance().appSecret;
        this.terminalSn = StoreSdk.getInstance().terminalSn;
        this.terminalModel = StoreSdk.getInstance().terminalModel;
    }

    public static StoreSdkCustom getInstance() {
        if (instance == null) {
            synchronized (StoreSdkCustom.class) {
                if (instance == null) {
                    instance = new StoreSdkCustom();
                }
            }
        }
        return instance;
    }

    /**
     * Get FileUploader instance
     *
     * @return FileUploader instance
     * @throws NotInitException
     */
    public FileUploader fileUploader() throws NotInitException {
        if (terminalSn == null) {
            throw new NotInitException("Not initialized");
        }
        if (fileUploader == null) {
            fileUploader = new FileUploader(url, appKey, appSecret, terminalSn);
        }
        fileUploader.setBaseUrl(getDcUrl(context, fileUploader.getBaseUrl(), false));
        fileUploader.setProxyDelegate(BaseApiService.getInstance(context));
        return fileUploader;
    }


}
