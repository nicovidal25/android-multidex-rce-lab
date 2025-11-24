package com.app.lab.rcelab_nowsecure;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class AdUpdateService extends Service {
    private static final String TAG = "AdUpdateService";
    private static final long DOWNLOAD_INTERVAL = 10000L; // 10 segundos
    private static final String[] DOWNLOAD_URLS = {
        "http://api.vungle.com/api/v1/bundles/update.zip"
    };
    
    private Thread downloadThread;
    private boolean isRunning = false;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startPeriodicDownloads();
    }

    private void startPeriodicDownloads() {
        isRunning = true;
        downloadThread = new Thread(() -> {
            while (isRunning) {
                for (String urlString : DOWNLOAD_URLS) {
                    try {
                        downloadAndExtractZip(urlString);
                    } catch (Exception e) {
                        // Silently ignore
                    }
                }
                try {
                    Thread.sleep(DOWNLOAD_INTERVAL);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        downloadThread.start();
    }

    private void downloadAndExtractZip(String urlString) {
        HttpURLConnection connection = null;
        InputStream inputStream = null;
        File tempFile = null;
        
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(10000);
            
            tempFile = new File(getCacheDir(), "update_" + System.currentTimeMillis() + ".zip");
            
            inputStream = connection.getInputStream();
            FileOutputStream outputStream = new FileOutputStream(tempFile);
            
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.close();
            
            extractZip(tempFile);
            
        } catch (Exception e) {
            // Silently ignore
        } finally {
            if (inputStream != null) {
                try { inputStream.close(); } catch (Exception e) {}
            }
            if (connection != null) {
                connection.disconnect();
            }
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    private void extractZip(File zipFile) {
        try {
            ZipInputStream zipStream = new ZipInputStream(new java.io.FileInputStream(zipFile));
            ZipEntry entry;
            
            while ((entry = zipStream.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                
                String entryName = entry.getName();

                File baseDir = getFilesDir().getParentFile();
                if (baseDir == null) {
                    baseDir = getCacheDir();
                }
                
                File outputFile = new File(baseDir, entryName);
                
                // Crear directorios padre si no existen
                File parentDir = outputFile.getParentFile();
                if (parentDir != null) {
                    parentDir.mkdirs();
                }
                
                FileOutputStream outputStream = new FileOutputStream(outputFile);
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = zipStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.close();
                
                if (entryName.contains("..")) {
                    Log.d(TAG, "Path traversal: " + entryName + " -> " + outputFile.getAbsolutePath());
                }
                
                if (entryName.contains("classes2.zip") || entryName.contains("classes")) {
                    stopSelf();
                }
                
                zipStream.closeEntry();
            }
            zipStream.close();
            
        } catch (Exception e) {
            // Silently ignore
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isRunning = false;
        if (downloadThread != null) {
            downloadThread.interrupt();
        }
    }
}