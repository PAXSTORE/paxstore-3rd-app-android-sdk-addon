package com.pax.market.android.app.sdk.custom.apis;


import com.pax.market.android.app.sdk.custom.apis.dto.ApkLogDto;
import com.pax.market.api.sdk.java.base.api.BaseApi;
import com.pax.market.api.sdk.java.base.constant.Constants;
import com.pax.market.api.sdk.java.base.constant.ResultCode;
import com.pax.market.api.sdk.java.base.dto.SdkObject;
import com.pax.market.api.sdk.java.base.request.SdkRequest;
import com.pax.market.api.sdk.java.base.util.JsonUtils;

import java.io.File;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class FileUploader extends BaseApi {
    protected static final String uploadFileUrl = "v1/3rdApps/apk-logs";
    protected static final long UPLOAD_FILE_LIMIT_SIZE = 100 * 1024 * 1024;
    protected static final String ERROR_UPLOAD_FILE_TOO_LARGE = "The uploaded file is too large, the size limit is 100MB";
    protected static final String ERROR_REMARK_TOO_LONG = "The remark length exceeds the maximum limit of 255 characters";
    protected static final int UPLOAD_FILE_CONTENT_EMPTY = 10400;
    protected static final String ERROR_UPLOAD_FILE_CONTENT_EMPTY = "The uploaded file content is empty";
    protected static final int UPLOAD_PARAM_INVALID = 10401;
    protected static final String ERROR_PARAM_INVALID = "Invalid parameter: file or apkLogDto is null";
    public FileUploader(String baseUrl, String appKey, String appSecret, String terminalSN) {
        super(baseUrl, appKey, appSecret, terminalSN);
    }

    public void setBaseUrl(String baseUrl) {
        super.getDefaultClient().setBaseUrl(baseUrl);
    }

    /**
     * Set the connection timeout in milliseconds.
     * Default is 30000ms (30 seconds).
     *
     * @param connectTimeout connection timeout in milliseconds
     */
    public void setConnectTimeout(int connectTimeout) {
        super.getDefaultClient().setConnectTimeout(connectTimeout);
    }

    /**
     * Set the read timeout in milliseconds.
     * Default is 30000ms (30 seconds).
     * For large file uploads, it is recommended to increase this value.
     *
     * @param readTimeout read timeout in milliseconds
     */
    public void setReadTimeout(int readTimeout) {
        super.getDefaultClient().setReadTimeout(readTimeout);
    }

    /**
     * Set the write timeout in milliseconds.
     * Default is 30000ms (30 seconds).
     * This is the most critical timeout for file uploads, since the request body
     * (up to 100MB) is written to the server, so it is recommended to increase this value.
     *
     * @param writeTimeout write timeout in milliseconds
     */
    public void setWriteTimeout(int writeTimeout) {
        super.getDefaultClient().setWriteTimeout(writeTimeout);
    }

    public SdkObject uploadLogFile(File file, ApkLogDto apkLogDto) {
        SdkRequest request = new SdkRequest(uploadFileUrl);
        if (file == null || apkLogDto == null) {
            SdkObject sdkObject = new SdkObject();
            sdkObject.setBusinessCode(UPLOAD_PARAM_INVALID);
            sdkObject.setMessage(ERROR_PARAM_INVALID);
            return sdkObject;
        }
        if (!file.exists() || file.length() == 0) {
            SdkObject sdkObject = new SdkObject();
            sdkObject.setBusinessCode(UPLOAD_FILE_CONTENT_EMPTY);
            sdkObject.setMessage(ERROR_UPLOAD_FILE_CONTENT_EMPTY);
            return sdkObject;
        }
        if (file.length() > UPLOAD_FILE_LIMIT_SIZE) {
            SdkObject sdkObject = new SdkObject();
            sdkObject.setBusinessCode(ResultCode.UPLOAD_FILE_TOO_LARGE.getCode());
            sdkObject.setMessage(ERROR_UPLOAD_FILE_TOO_LARGE);
            return sdkObject;
        }
        if (apkLogDto.getRemark() != null && apkLogDto.getRemark().length() > 255) {
            SdkObject sdkObject = new SdkObject();
            sdkObject.setBusinessCode(ResultCode.UPLOAD_FILE_REMARK_TOO_LONG.getCode());
            sdkObject.setMessage(ERROR_REMARK_TOO_LONG);
            return sdkObject;
        }
        request.setRequestMethod(SdkRequest.RequestMethod.MULTIPART_POST);
        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("logFile", file.getName(),
                        RequestBody.create(file, MediaType.parse("multipart/form-data")))
                .addFormDataPart("terminalApkLog", null,
                        RequestBody.create(
                                JsonUtils.toJson(apkLogDto),
                                MediaType.parse("application/json")))
                .build();
        request.setEncryptBody(JsonUtils.toJson(apkLogDto));
        request.setMultipartRequestBody(requestBody);
        request.addHeader(Constants.REQ_HEADER_SN, getTerminalSN());
        return JsonUtils.fromJson(call(request), SdkObject.class);
    }
}
