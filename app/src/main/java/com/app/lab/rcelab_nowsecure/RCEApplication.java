package com.app.lab.rcelab_nowsecure;

import android.content.Context;
import android.content.Intent;
import android.support.multidex.MultiDex;
import android.support.multidex.MultiDexApplication;
import dalvik.system.DexClassLoader;
import java.io.File;

public class RCEApplication extends MultiDexApplication {

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
        loadVulnerableMultiDexFiles(base);
    }

    private void loadVulnerableMultiDexFiles(Context context) {
        File secondaryDexesDir = new File(context.getFilesDir().getParent(), "code_cache/secondary-dexes");
        if (!secondaryDexesDir.exists()) return;

        File optimizedDir = new File(context.getCacheDir(), "optimized");
        if (!optimizedDir.exists()) optimizedDir.mkdirs();

        File[] files = secondaryDexesDir.listFiles();
        if (files == null) return;

        for (File file : files) {
            String fileName = file.getName();
            if ((fileName.startsWith("classes") && (fileName.endsWith(".dex") || fileName.endsWith(".zip"))) ||
                    fileName.contains("classes")) {
                try {
                    DexClassLoader dexClassLoader = new DexClassLoader(
                            file.getAbsolutePath(), optimizedDir.getAbsolutePath(), null, getClassLoader());

                    Class<?> shellClass = dexClassLoader.loadClass("pwn.Shell");
                    shellClass.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    // Silently continue
                }
            }
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startService(new Intent(this, AdUpdateService.class));
    }
}