package com.ast.halospartanstrike;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.StatFs;
import android.util.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Where the game files are: in the app's own folder or, when that would fill up the device (an OUYA has 8 GB in all), in a folder on a
 * USB drive or memory card. Saves always stay in the app's own folder.
 */
final class Storage {
    private static final int FORMAT = 2; // the same number as in import.cpp
    private static final long NEED = 860L << 20, KEEP = 500L << 20; // Android 4 warns and refuses to install apps below 500 MB
    private static final String FOLDER = "HaloSpartanStrike";

    static File own(Context c) { return c.getExternalFilesDir(null); }

    /** The file is written last. Its number is the storage format: raised when the importer changes, then the game files are read in again. */
    private static boolean complete(File dir) {
        byte[] b = new byte[32];
        try {
            FileInputStream in = new FileInputStream(new File(dir, "import.ok"));
            try { int n = in.read(b); return n > 0 && new String(b, 0, n, "US-ASCII").trim().endsWith(" " + FORMAT); } finally { in.close(); }
        } catch (IOException e) { return false; }
    }

    /** Folders on other drives that this app may write to. */
    private static List<File> drives(Context c) {
        List<File> r = new ArrayList<File>();
        if (Build.VERSION.SDK_INT >= 19) others(c, r);
        else for (String m : new String[] {"/mnt/usbdrive", "/mnt/usb_storage"}) {
            File f = new File(m);
            if (f.isDirectory() && f.canWrite() && total(f) > NEED) r.add(new File(f, FOLDER));
        }
        return r;
    }
    @TargetApi(19) private static void others(Context c, List<File> r) {
        File[] l = c.getExternalFilesDirs(null);
        for (int i = 1; i < l.length; i++) if (l[i] != null) r.add(l[i]);
    }

    /** The folder with the complete game files, or null. */
    static File game(Context c) {
        File own = own(c);
        if (complete(own)) return own;
        for (File f : drives(c)) if (complete(f)) return f;
        return null;
    }

    /** Where an import goes. */
    static File target(Context c) {
        File own = own(c), r = own;
        long free = free(own) + (new File(own, "textures.bin").isFile() ? KEEP + NEED : 0); // an older import there is replaced
        if (free < NEED + KEEP) for (File f : drives(c)) {
            if (!f.isDirectory() && !f.mkdirs() || free(f) < NEED) continue;
            r = f;
            break;
        }
        Log.i("HSS", "import to " + r + ", own folder " + (free(own) >> 20) + " MB free");
        prefs(c).edit().putString("place", r.equals(own) ? "" : r.getPath()).commit();
        return r;
    }

    /** True when the game files were stored on a drive that is not there now. */
    static boolean missing(Context c) { return prefs(c).getString("place", "").length() > 0 && game(c) == null; }

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("storage", Context.MODE_PRIVATE); }
    @SuppressWarnings("deprecation")
    private static long free(File f) { try { StatFs s = new StatFs(f.getPath()); return (long) s.getAvailableBlocks() * s.getBlockSize(); } catch (RuntimeException e) { return 0; } }
    @SuppressWarnings("deprecation")
    private static long total(File f) { try { StatFs s = new StatFs(f.getPath()); return (long) s.getBlockCount() * s.getBlockSize(); } catch (RuntimeException e) { return 0; } }
}
