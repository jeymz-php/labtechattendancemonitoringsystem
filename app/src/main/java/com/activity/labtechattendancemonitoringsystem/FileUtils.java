package com.activity.labtechattendancemonitoringsystem;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class FileUtils {

    public static MultipartBody.Part createImagePart(Context context, Uri uri, String partName) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        String mimeType = resolver.getType(uri);
        if (mimeType == null) mimeType = "image/jpeg";

        InputStream inputStream = resolver.openInputStream(uri);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[4096];
        int read;
        while (inputStream != null && (read = inputStream.read(data)) != -1) {
            buffer.write(data, 0, read);
        }
        if (inputStream != null) inputStream.close();

        byte[] bytes = buffer.toByteArray();
        String fileName = getFileName(context, uri);

        RequestBody requestBody = RequestBody.create(MediaType.parse(mimeType), bytes);
        return MultipartBody.Part.createFormData(partName, fileName, requestBody);
    }

    private static String getFileName(Context context, Uri uri) {
        String name = "photo.jpg";
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    name = cursor.getString(idx);
                }
            }
        } catch (Exception ignored) {
        }
        return name;
    }

    public static RequestBody createTextPart(String value) {
        return RequestBody.create(MediaType.parse("text/plain"), value);
    }
}