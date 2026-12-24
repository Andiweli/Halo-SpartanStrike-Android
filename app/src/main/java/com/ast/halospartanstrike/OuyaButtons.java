package com.ast.halospartanstrike;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

/**
 * Button pictures and texts for the OUYA controller: O, U, Y, A in place of A, X, Y, B. Made once from the player's own game files,
 * into the folder "ouya". The game files stay as they are, the native side opens the files of this folder instead (altFiles).
 */
final class OuyaButtons {
    /** Reads and writes the pictures, so that the drawing itself does not depend on Android. */
    interface Pictures { int[] read(File f, int[] size) throws IOException; void write(File f, int[] px, int w, int h) throws IOException; }

    private static final String VERSION = "1", GFX = "Scaleform/GFx/", MENU = "_bmp.Menu.XboxButtons.", TEXTS = "core.BlueResourceiOS.lzma";
    // parts of the colour in red, green and blue
    private static final float[] GREEN = {.05f, .78f, .3f}, YELLOW = {1.05f, .98f, -.1f};
    // letters as lines in a box of 1 x 1, NaN lifts the pen
    private static final float N = Float.NaN;
    private static final float[] O = {.3f, 0, .7f, 0, 1, .2f, 1, .8f, .7f, 1, .3f, 1, 0, .8f, 0, .2f, .3f, 0}, U = {0, 0, 0, .8f, .3f, 1, .7f, 1, 1, .8f, 1, 0},
        Y = {0, 0, 0, .2f, .5f, .55f, 1, .2f, 1, 0, N, N, .5f, .55f, .5f, 1}, A = {0, 1, 0, .3f, .3f, 0, .7f, 0, 1, .3f, 1, 1, N, N, 0, .62f, 1, .62f};
    // the text "Press A to continue" (the same key in all languages). All other texts show a picture or the marked button.
    private static final long[] KEY_A = {0x756aef07e9fbef16L};

    /** Returns true when the folder is complete. */
    static boolean prepare(File files, Pictures p) throws IOException {
        File out = new File(files, "ouya"), app = new File(files, "Game.app"), ok = new File(out, "ok");
        if (ok.isFile() && new String(all(new FileInputStream(ok)), "UTF-8").equals(VERSION)) return true;
        if (!out.isDirectory() && !out.mkdirs()) throw new IOException("no folder " + out);
        if (ok.exists() && !ok.delete()) throw new IOException("cannot replace " + ok);
        int[] s = new int[2], red = p.read(new File(app, GFX + MENU + "A_icon.tga"), s), blue = p.read(new File(app, GFX + MENU + "Y_icon.tga"), s);
        int w = s[0], h = s[1];
        if (w != 55 || h != 55) throw new IOException("other pictures than expected");
        // menus
        p.write(new File(out, MENU + "B_icon.tga"), red, w, h); // the red A is there already
        p.write(new File(out, MENU + "Y_icon.tga"), recolour(blue, YELLOW), w, h);
        p.write(new File(out, MENU + "A_icon.tga"), big(recolour(red, GREEN), w, O), w, h);
        p.write(new File(out, MENU + "X_icon.tga"), big(blue.clone(), w, U), w, h);
        // tutorial: single buttons, lit
        String[] to = {"Active_B_162278_.png.tga", "Active_A_246435_.png.tga", "Active_X_697067_.png.tga"};
        for (int i = 0; i < 3; i++) {
            int[] m = p.read(new File(app, GFX + "Active_A_246435_.png.tga"), s);
            if (i > 0) small(m, s[0], 14, 13, i == 1 ? O : U, 0xf0332c24, .75f);
            p.write(new File(out, to[i]), m, s[0], s[1]);
        }
        // tutorial: the whole controller
        String n = "controller_base_978928_.png.tga";
        int[] m = p.read(new File(app, GFX + n), s);
        small(m, s[0], 166, 53, U, 0xffffffff, .7f); small(m, s[0], 195, 53, A, 0xffffffff, .7f); small(m, s[0], 181, 68, O, 0xffffffff, .7f);
        p.write(new File(out, n), m, s[0], s[1]);
        // settings: overview of the controls
        n = "_bmp.Menu.ControlsScreen.settings_controls_controllerIOS_graphic.tga";
        m = p.read(new File(app, GFX + n), s);
        small(m, s[0], 290, 163, U, 0xffffffff, .7f); small(m, s[0], 335, 163, A, 0xffffffff, .7f); small(m, s[0], 312, 185, O, 0xffffffff, .7f);
        p.write(new File(out, n), m, s[0], s[1]);
        texts(new File(app, TEXTS), new File(out, TEXTS));
        FileOutputStream f = new FileOutputStream(ok);
        try { f.write(VERSION.getBytes("UTF-8")); } finally { f.close(); }
        return true;
    }

    private static int[] recolour(int[] px, float[] c) {
        int[] r = new int[px.length];
        for (int i = 0; i < r.length; i++) {
            int v = px[i], a = v >> 16 & 255, g = v >> 8 & 255, b = v & 255, lo = Math.min(a, Math.min(g, b)), d = Math.max(a, Math.max(g, b)) - lo;
            r[i] = v & 0xff000000 | clamp(lo + d * c[0]) << 16 | clamp(lo + d * c[1]) << 8 | clamp(lo + d * c[2]);
        }
        return r;
    }

    /** Menu button: takes the letter out of the disc (its shade depends on the distance from the middle only) and draws another one. */
    private static int[] big(int[] px, int w, float[] letter) {
        final float mid = 27.2f;
        for (int y = 17; y < 38; y++) for (int x = 17; x < 38; x++) {
            double r = Math.sqrt((x - mid) * (x - mid) + (y - mid) * (y - mid));
            if (r > 9) continue;
            // the row through the middle, left of the letter
            double at = Math.min(mid - Math.max(r, 5.5), 21.5);
            int i = (int) at;
            px[y * w + x] = mix(px[27 * w + i], px[27 * w + i + 1], (float) (at - i));
        }
        int[] base = px.clone();
        for (int y = 17; y < 38; y++) for (int x = 17; x < 38; x++) {
            float d = distance(letter, x - 24.4f, y - 22.6f, 5.8f, 9f);
            int v = base[y * w + x], hi = Math.max(v >> 16 & 255, Math.max(v >> 8 & 255, v & 255));
            float k = hi == 0 ? 1 : 255f / hi;
            int light = v & 0xff000000 | clamp((v >> 16 & 255) * k + 14) << 16 | clamp((v >> 8 & 255) * k + 14) << 8 | clamp((v & 255) * k + 14);
            v = mix(v, light, Math.max(0, Math.min(1, (3 - d) / 1.6f)) * .7f);
            px[y * w + x] = mix(v, 0xff020216, Math.max(0, Math.min(1, 1.4f - d)));
        }
        return px;
    }

    /** Small letter (about 6 x 7 pixels, its corner at x, y): the old one is filled from its left and right edge. */
    private static void small(int[] px, int w, int x, int y, float[] letter, int colour, float half) {
        for (int j = y - 1; j < y + 9; j++) {
            int l = px[j * w + x - 1], r = px[j * w + x + 8];
            for (int i = 0; i < 8; i++) px[j * w + x + i] = mix(l, r, (i + 1) / 9f);
        }
        for (int j = -1; j < 9; j++) for (int i = -1; i < 8; i++) {
            float d = distance(letter, i - .7f, j - .5f, 4.6f, 6f);
            int at = (y + j) * w + x + i;
            px[at] = mix(px[at], colour, Math.max(0, Math.min(1, half + .5f - d)));
        }
    }

    private static float distance(float[] l, float x, float y, float w, float h) {
        float best = 1e9f;
        for (int i = 0; i + 3 < l.length; i += 2) {
            if (l[i] != l[i] || l[i + 2] != l[i + 2]) continue;
            float ax = l[i] * w, ay = l[i + 1] * h, bx = l[i + 2] * w - ax, by = l[i + 3] * h - ay, t = bx * bx + by * by;
            t = t == 0 ? 0 : Math.max(0, Math.min(1, ((x - ax) * bx + (y - ay) * by) / t));
            best = Math.min(best, (float) Math.sqrt((ax + bx * t - x) * (ax + bx * t - x) + (ay + by * t - y) * (ay + by * t - y)));
        }
        return best;
    }

    private static int mix(int a, int b, float t) {
        int r = 0;
        for (int s = 0; s < 32; s += 8) r |= clamp((a >>> s & 255) * (1 - t) + (b >>> s & 255) * t) << s;
        return r;
    }
    private static int clamp(float v) { return v <= 0 ? 0 : v >= 255 ? 255 : (int) (v + .5f); }

    /** The text file, as the import left it: 9 bytes of the original head, then a zlib stream. In it: key (8 bytes), length (4 bytes), text. Only single letters change, no length does. */
    private static void texts(File from, File to) throws IOException {
        byte[] file = all(new FileInputStream(from)), d = all(new InflaterInputStream(new java.io.ByteArrayInputStream(file, 9, file.length - 9)));
        if (change(d, KEY_A, 'A', 'O') == 0) throw new IOException("no button texts found");
        FileOutputStream f = new FileOutputStream(to);
        try {
            f.write(file, 0, 9);
            DeflaterOutputStream z = new DeflaterOutputStream(f, new Deflater(1), 65536);
            z.write(d); z.finish();
        } finally { f.close(); }
    }

    private static int change(byte[] d, long[] keys, char from, char to) {
        int found = 0;
        for (long key : keys) {
            byte first = (byte) (key >>> 56);
            for (int i = 0; i + 12 < d.length; i++) {
                if (d[i] != first) continue;
                int k = 1;
                while (k < 8 && d[i + k] == (byte) (key >>> 56 - 8 * k)) k++;
                if (k < 8) continue;
                int n = d[i + 8] & 255 | (d[i + 9] & 255) << 8 | (d[i + 10] & 255) << 16 | d[i + 11] << 24, s = i + 12;
                if (n < 2 || n > 2000 || s + n > d.length || d[s + n - 1] != 0) continue;
                for (int j = s; j < s + n - 1; j++) if (d[j] == from && !letter(d, j - 1, s) && !letter(d, j + 1, s)) { d[j] = (byte) to; found++; }
            }
        }
        return found;
    }
    private static boolean letter(byte[] d, int i, int start) {
        if (i < start) return false;
        int c = d[i];
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '\'';
    }

    private static byte[] all(InputStream in) throws IOException {
        try {
            ByteArrayOutputStream o = new ByteArrayOutputStream(1 << 21);
            byte[] b = new byte[65536];
            for (int n; (n = in.read(b)) > 0; ) o.write(b, 0, n);
            return o.toByteArray();
        } finally { in.close(); }
    }
}
