package com.example.farmersmarketplaceapp.utils;

import android.content.Context;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class FileUtils {
    public static File getFile(Context context, Uri uri) {
        try {
            // Create a temporary file in the cache directory
            File destination = new File(context.getCacheDir(), "upload_image_" + System.currentTimeMillis() + ".jpg");

            InputStream input = context.getContentResolver().openInputStream(uri);
            OutputStream output = new FileOutputStream(destination);

            byte[] buffer = new byte[4 * 1024]; // 4KB buffer
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            output.flush();
            input.close();
            output.close();

            return destination;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}