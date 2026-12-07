package com.my.televip.features.extra;

import android.app.AndroidAppHelper;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.media.MediaMuxer;

import com.my.televip.logging.Logger;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Metadata cleaning for non-JPEG uploads: Office/OpenDocument files (author, company...), PDF (author, creator,
 * producer) and MP4 videos that carry a GPS location (remuxed without re-encoding).
 * Always works on a copy in the app cache, keeping the original file name so the chat shows the right name.
 */
class FileCleaner {

    static String clean(String path) {
        try {
            File src = new File(path);
            if (!src.isFile() || src.length() < 16 || src.length() > 100L * 1024 * 1024) return null;
            byte[] head = new byte[12];
            try (InputStream in = new FileInputStream(src)) {
                if (in.read(head) < 12) return null;
            }
            String lower = src.getName().toLowerCase();
            File dst = target(src);
            if (dst == null) return null;
            if (dst.isFile() && dst.length() > 0) return dst.getAbsolutePath();
            boolean done = false;
            if (head[0] == 'P' && head[1] == 'K' && lower.matches(".*\\.(docx|xlsx|pptx|odt|ods|odp)$")) done = office(src, dst);
            else if (head[0] == '%' && head[1] == 'P' && head[2] == 'D' && head[3] == 'F') done = pdf(src, dst);
            else if (head[4] == 'f' && head[5] == 't' && head[6] == 'y' && head[7] == 'p') done = video(src, dst);
            if (!done) {
                dst.delete();
                return null;
            }
            return dst.getAbsolutePath();
        } catch (Throwable t) {
            Logger.e(t);
            return null;
        }
    }

    private static File target(File src) {
        android.app.Application app = AndroidAppHelper.currentApplication();
        if (app == null) return null;
        File dir = new File(new File(app.getCacheDir(), "opgram_clean"), Integer.toHexString((src.getAbsolutePath() + src.length() + src.lastModified()).hashCode()));
        if (!dir.isDirectory() && !dir.mkdirs()) return null;
        return new File(dir, src.getName());
    }

    // ---- Office / OpenDocument ----

    private static final Pattern[] OFFICE = {
            Pattern.compile("(<(?:dc:creator|cp:lastModifiedBy|cp:keywords|dc:description|Company|Manager|meta:initial-creator|meta:generator|meta:user-defined)[^>]*>)[^<]+"),
    };

    private static boolean office(File src, File dst) throws Exception {
        boolean changed = false;
        try (ZipFile zf = new ZipFile(src); ZipOutputStream out = new ZipOutputStream(new FileOutputStream(dst))) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                byte[] data = readAll(zf.getInputStream(e));
                String n = e.getName();
                if (n.equals("docProps/core.xml") || n.equals("docProps/app.xml") || n.equals("meta.xml")) {
                    String s = new String(data, StandardCharsets.UTF_8);
                    String r = s;
                    for (Pattern p : OFFICE) r = p.matcher(r).replaceAll("$1");
                    if (!r.equals(s)) {
                        data = r.getBytes(StandardCharsets.UTF_8);
                        changed = true;
                    }
                }
                ZipEntry ne = new ZipEntry(n);
                if (e.getMethod() == ZipEntry.STORED) {
                    CRC32 crc = new CRC32();
                    crc.update(data);
                    ne.setMethod(ZipEntry.STORED);
                    ne.setSize(data.length);
                    ne.setCompressedSize(data.length);
                    ne.setCrc(crc.getValue());
                }
                out.putNextEntry(ne);
                out.write(data);
                out.closeEntry();
            }
        }
        return changed;
    }

    // ---- PDF (same-length blanking keeps the xref table valid) ----

    private static final Pattern PDF = Pattern.compile("/(Author|Creator|Producer|Keywords)\\s*\\(([^)]*)\\)");

    private static boolean pdf(File src, File dst) throws Exception {
        byte[] data = readAll(new FileInputStream(src));
        String s = new String(data, StandardCharsets.ISO_8859_1);
        Matcher m = PDF.matcher(s);
        boolean changed = false;
        while (m.find()) {
            if (m.group(2).trim().isEmpty()) continue;
            for (int i = m.start(2); i < m.end(2); i++) data[i] = ' ';
            changed = true;
        }
        if (changed) try (FileOutputStream o = new FileOutputStream(dst)) { o.write(data); }
        return changed;
    }

    // ---- MP4 with GPS: remux without location ----

    private static boolean video(File src, File dst) throws Exception {
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        int rotation = 0;
        try {
            r.setDataSource(src.getAbsolutePath());
            if (r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_LOCATION) == null) return false;
            String rot = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
            if (rot != null) rotation = Integer.parseInt(rot);
        } finally {
            r.release();
        }
        MediaExtractor ex = new MediaExtractor();
        MediaMuxer mux = null;
        boolean started = false;
        try {
            ex.setDataSource(src.getAbsolutePath());
            mux = new MediaMuxer(dst.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            mux.setOrientationHint(rotation);
            List<Integer> map = new ArrayList<>();
            int maxSize = 1 << 20;
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat f = ex.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (mime != null && (mime.startsWith("video/") || mime.startsWith("audio/"))) {
                    ex.selectTrack(i);
                    map.add(mux.addTrack(f));
                    if (f.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) maxSize = Math.max(maxSize, f.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE));
                } else {
                    map.add(-1);
                }
            }
            mux.start();
            started = true;
            ByteBuffer buf = ByteBuffer.allocate(maxSize);
            android.media.MediaCodec.BufferInfo info = new android.media.MediaCodec.BufferInfo();
            while (true) {
                buf.clear();
                int size = ex.readSampleData(buf, 0);
                if (size < 0) break;
                info.set(0, size, ex.getSampleTime(), ex.getSampleFlags());
                int idx = map.get(ex.getSampleTrackIndex());
                if (idx >= 0) mux.writeSampleData(idx, buf, info);
                ex.advance();
            }
            return true;
        } finally {
            try { if (mux != null) { if (started) mux.stop(); mux.release(); } } catch (Throwable ignored) {}
            ex.release();
        }
    }

    private static byte[] readAll(InputStream in) throws Exception {
        try (InputStream i = in) {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = i.read(buf)) > 0) b.write(buf, 0, n);
            return b.toByteArray();
        }
    }
}
