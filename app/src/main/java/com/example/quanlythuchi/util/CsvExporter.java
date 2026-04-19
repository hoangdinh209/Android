package com.example.quanlythuchi.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.core.content.FileProvider;

import com.example.quanlythuchi.model.Transaction;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Xuất danh sách giao dịch ra file CSV và chia sẻ qua Intent.
 * File được lưu trong cacheDir/exports và chia sẻ qua FileProvider.
 */
public class CsvExporter {

    /**
     * Tạo file CSV chứa danh sách giao dịch.
     * @return File CSV đã tạo
     */
    public static File exportToCsv(Context context, List<Transaction> transactions)
            throws IOException {
        File exportDir = new File(context.getCacheDir(), "exports");
        if (!exportDir.exists() && !exportDir.mkdirs()) {
            throw new IOException("Không tạo được thư mục xuất file");
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        File file = new File(exportDir, "QuanLyThuChi_" + timestamp + ".csv");

        FileWriter writer = new FileWriter(file);
        try {
            // BOM UTF-8 để Excel mở được tiếng Việt
            writer.write('\ufeff');
            // Header
            writer.write("Ngày,Loại,Danh mục,Số tiền (VND),Ghi chú\n");

            double totalIncome = 0, totalExpense = 0;
            for (Transaction t : transactions) {
                writer.write(escape(t.getDate()));
                writer.write(",");
                writer.write(t.isIncome() ? "Thu" : "Chi");
                writer.write(",");
                writer.write(escape(t.getCategory()));
                writer.write(",");
                writer.write(String.valueOf((long) t.getAmount()));
                writer.write(",");
                writer.write(escape(t.getNote()));
                writer.write("\n");

                if (t.isIncome()) totalIncome += t.getAmount();
                else totalExpense += t.getAmount();
            }

            // Tổng kết cuối file
            writer.write("\n");
            writer.write(",,,Tổng thu:," + (long) totalIncome + "\n");
            writer.write(",,,Tổng chi:," + (long) totalExpense + "\n");
            writer.write(",,,Số dư:," + (long) (totalIncome - totalExpense) + "\n");
        } finally {
            writer.close();
        }
        return file;
    }

    /** Mở share sheet để gửi file qua email/drive/zalo */
    public static void shareCsv(Context context, File file) {
        Uri uri = FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                file);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.putExtra(Intent.EXTRA_SUBJECT, "Báo cáo Quản lý Thu Chi");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(intent, "Chia sẻ báo cáo qua"));
    }

    /** Escape cho CSV: bọc dấu phẩy, xuống dòng, ngoặc kép trong "..." */
    private static String escape(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
