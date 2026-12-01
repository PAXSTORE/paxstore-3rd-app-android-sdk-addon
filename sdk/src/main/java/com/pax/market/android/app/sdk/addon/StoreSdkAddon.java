package com.pax.market.android.app.sdk.addon;

import com.pax.market.android.app.sdk.BaseApiService;
import com.pax.market.android.app.sdk.StoreSdk;
import com.pax.market.android.app.sdk.addon.apis.FileUploader;
import com.pax.market.api.sdk.java.base.exception.NotInitException;

/**
 * The entry of the addon SDK,
 * which only provides the upload log file function.
 */
public class StoreSdkAddon extends StoreSdk {


    private static volatile StoreSdkAddon instance;

    private FileUploader fileUploader;


    public StoreSdkAddon() {
        StoreSdk.getInstance().acquireSemaphore();
        this.context = StoreSdk.getInstance().context;
        this.url = StoreSdk.getInstance().url;
        this.appKey = StoreSdk.getInstance().appKey;
        this.appSecret = StoreSdk.getInstance().appSecret;
        this.terminalSn = StoreSdk.getInstance().terminalSn;
        this.terminalModel = StoreSdk.getInstance().terminalModel;
    }

    public static StoreSdkAddon getInstance() {
        if (instance == null) {
            synchronized (StoreSdkAddon.class) {
                if (instance == null) {
                    instance = new StoreSdkAddon();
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
