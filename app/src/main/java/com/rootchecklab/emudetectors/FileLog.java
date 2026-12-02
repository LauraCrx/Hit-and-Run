package com.rootchecklab.emudetectors;

import android.util.Log;

/** Minimal compatibility implementation for the FileLog.e call in the supplied source. */
public final class FileLog {
    private FileLog() {}
    public static void e(Throwable error) {
        Log.e("EmuDetectorsLab", "EmuInputDevicesDetector error", error);
    }
}
