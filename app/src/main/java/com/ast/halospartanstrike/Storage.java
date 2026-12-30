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
 * Where the game files are: in the app's own folder or, when that would fill up the device (an OUYA has 8 GB in all), in the same
 * folder on a USB drive or memory card: Android/data/(package)/files everywhere.
 *
 * On the OUYA "the app's own folder" is the internal storage or the USB drive, depending on where the app is installed and on the settings.
 * That can change at any time, so on Android before 4.4 both are looked at: game files and saves are used where they are.
 */
final class Storage {
    private static final int FORMAT = 2; // the same number as in import.cpp
    private static final long NEED = 860L << 20, KEEP = 500L << 20; // Android 4 warns and refuses to install apps below 500 MB
    private static final String[] USB = {"/mnt/usbdrive", "/mnt/usb_storage"}; // Android before 4.4 has no call for other drives
    private static final String INTERNAL = "/storage/sdcard0";
    private static final String OLD = "HaloSpartanStrike"; // version 1.0 used this folder on a USB drive

    static File own(Context c) { return c.getExternalFilesDir(null); }

    /** The file is written last. Its number is the storage format: raised when the importer changes, then the game files are read in again. */
    private static boolean complete(File dir) {
        byte[] b = new byte[32];
        try {
            FileInputStream in = new FileInputStream(new File(dir, "import.ok"));
            try { int n = in.read(b); return n > 0 && new String(b, 0, n, "US-ASCII").trim().endsWith(" " + FORMAT); } finally { in.close(); }
        } catch (IOException e) { return false; }
    }

    /** Folders on other drives that this app may write to. On Android before 4.4 the app's own folder can be one of them. */
    private static List<File> drives(Context c) {
        List<File> r = new ArrayList<File>();
        if (Build.VERSION.SDK_INT >= 19) others(c, r);
        else {
            for (File f : second(c)) r.add(f);
            for (String m : USB) {
                File f = new File(m);
                if (f.isDirectory() && f.canWrite() && total(f) > NEED && !r.contains(on(c, m))) r.add(on(c, m));
            }
        }
        return r;
    }

    /** Storage that Android before 4.4 does not tell about: on the OUYA the internal one when the USB drive is the app's own folder. */
    private static List<File> second(Context c) {
        List<File> r = new ArrayList<File>();
        String second = System.getenv("SECONDARY_STORAGE");
        for (String m : ((second == null ? "" : second) + ":" + INTERNAL).split(":")) {
            if (m.length() == 0 || !new File(m).canWrite()) continue;
            File f = on(c, m);
            if (!r.contains(f) && !f.equals(own(c))) r.add(f);
        }
        return r;
    }

    /** Where the saves are: where there are some already, the newest ones first. Without any: on the device, so that a USB drive can be left out. */
    static File saves(Context c) {
        File own = own(c), r = null;
        if (Build.VERSION.SDK_INT >= 19) return own;
        List<File> l = second(c);
        if (own != null) l.add(usb(own) ? l.size() : 0, own);
        for (String m : USB) if (new File(m).canWrite() && !l.contains(on(c, m))) l.add(on(c, m));
        long best = 0;
        for (File f : l) {
            long t = new File(f, "Documents/savedata.bin").lastModified();
            if (t > best) { best = t; r = f; }
        }
        if (r == null) for (File f : l) if (f.isDirectory() || f.mkdirs()) { r = f; break; }
        if (r == null) r = c.getFilesDir();
        Log.i("HSS", "saves in " + r + ", own folder " + own);
        return r;
    }
    @TargetApi(19) private static void others(Context c, List<File> r) {
        File[] l = c.getExternalFilesDirs(null);
        for (int i = 1; i < l.length; i++) if (l[i] != null) r.add(l[i]);
    }

    private static boolean usb(File f) { for (String m : USB) if (f.getPath().startsWith(m + "/")) return true; return false; }
    private static File on(Context c, String drive) { return new File(drive, "Android/data/" + c.getPackageName() + "/files"); }

    /**
     * Moves the game files of version 1.0 to the folder used now. On the same drive that only changes names. import.ok goes last, so
     * a move that was interrupted goes on at the next start. When it is not possible, the files are used where they are.
     */
    private static File adopt(Context c, String drive) {
        File old = new File(drive, OLD), to = on(c, drive);
        if (!complete(old)) return null;
        String[] l = old.list();
        boolean ok = l != null && (to.isDirectory() || to.mkdirs());
        if (ok) for (String n : l) ok &= !new File(to, n).exists(); // never over something that is there
        if (ok) for (String n : l) ok = ok && (n.equals("import.ok") || new File(old, n).renameTo(new File(to, n)));
        ok = ok && new File(old, "import.ok").renameTo(new File(to, "import.ok"));
        Log.i("HSS", "game files from " + old + " to " + to + (ok ? ": moved" : ": not moved"));
        if (!ok) return new File(old, "Game.app").isDirectory() ? old : null;
        old.delete(); // only works when it is empty
        prefs(c).edit().putString("place", to.getPath()).commit();
        return to;
    }

    /** The folder with the complete game files, or null. */
    static File game(Context c) {
        File own = own(c);
        if (complete(own)) return own;
        for (File f : drives(c)) if (complete(f)) return f;
        if (Build.VERSION.SDK_INT < 19) for (String m : USB) { File f = adopt(c, m); if (f != null) return f; }
        return null;
    }

    /** Where an import goes. */
    static File target(Context c) {
        File own = own(c), r = own;
        long free = free(own) + (new File(own, "textures.bin").isFile() ? KEEP + NEED : 0); // an older import there is replaced
        if (free < NEED + KEEP) for (File f : drives(c)) {
            if (!f.isDirectory() && !f.mkdirs() || free(f) < (Build.VERSION.SDK_INT >= 19 || usb(f) ? NEED : NEED + KEEP)) continue;
            r = f;
            break;
        }
        Log.i("HSS", "import to " + r + ", own folder " + (free(own) >> 20) + " MB free");
        prefs(c).edit().putString("place", r.equals(own) && !usb(r) ? "" : r.getPath()).commit();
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
