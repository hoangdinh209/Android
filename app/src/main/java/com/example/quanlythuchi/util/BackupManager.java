package com.example.quanlythuchi.util;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Sao lưu và khôi phục SQLite database.
 * Backup: copy file DB ra Uri do người dùng chọn (qua Storage Access Framework).
 * Restore: ghi đè file DB từ Uri được chọn.
 */
public class BackupManager {

    private static final String DB_NAME = "QuanLyThuChi.db";
    public static final String SUGGESTED_FILENAME = "QuanLyThuChi_backup.db";

    /** Sao lưu DB hiện tại ra Uri đích */
    public static void backupTo(Context context, Uri destUri) throws IOException {
        File dbFile = context.getDatabasePath(DB_NAME);
        if (!dbFile.exists()) {
            throw new IOException("Chưa có dữ liệu để sao lưu");
        }
        FileInputStream in = new FileInputStream(dbFile);
        OutputStream out = context.getContentResolver().openOutputStream(destUri);
        if (out == null) throw new IOException("Không mở được file đích");
        try {
            copy(in, out);
        } finally {
            try { in.close(); } catch (IOException ignored) {}
            try { out.close(); } catch (IOException ignored) {}
        }
    }

    /** Khôi phục DB từ Uri nguồn, ghi đè DB hiện tại */
    public static void restoreFrom(Context context, Uri srcUri) throws IOException {
        File dbFile = context.getDatabasePath(DB_NAME);
        // Đảm bảo thư mục databases tồn tại
        File parent = dbFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();

        InputStream in = context.getContentResolver().openInputStream(srcUri);
        if (in == null) throw new IOException("Không đọc được file nguồn");
        FileOutputStream out = new FileOutputStream(dbFile);
        try {
            copy(in, out);
        } finally {
            try { in.close(); } catch (IOException ignored) {}
            try { out.close(); } catch (IOException ignored) {}
        }

        // Xóa journal/shm/wal để tránh lỗi khi mở lại DB
        new File(dbFile.getPath() + "-journal").delete();
        new File(dbFile.getPath() + "-shm").delete();
        new File(dbFile.getPath() + "-wal").delete();
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            out.write(buf, 0, n);
        }
        out.flush();
    }
}
