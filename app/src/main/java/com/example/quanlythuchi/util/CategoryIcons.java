package com.example.quanlythuchi.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Map tên danh mục sang icon emoji tương ứng.
 * Dùng trong danh sách giao dịch và Spinner chọn danh mục.
 */
public class CategoryIcons {
    private static final Map<String, String> ICONS = new HashMap<>();
    private static final String DEFAULT_ICON = "📌";

    static {
        // Danh mục Chi
        ICONS.put("Ăn uống", "🍔");
        ICONS.put("Đi lại", "🚗");
        ICONS.put("Mua sắm", "🛍️");
        ICONS.put("Hóa đơn", "💡");
        ICONS.put("Sức khỏe", "💊");
        ICONS.put("Giải trí", "🎮");
        ICONS.put("Học tập", "📚");
        ICONS.put("Nhà ở", "🏠");
        // Danh mục Thu
        ICONS.put("Lương", "💰");
        ICONS.put("Thưởng", "🎁");
        ICONS.put("Đầu tư", "📈");
        ICONS.put("Quà tặng", "🎀");
        // Mặc định
        ICONS.put("Khác", "📌");
    }

    public static String getIcon(String category) {
        if (category == null) return DEFAULT_ICON;
        String icon = ICONS.get(category);
        return icon != null ? icon : DEFAULT_ICON;
    }

    /** Trả về "🍔 Ăn uống" - để dùng trong Spinner */
    public static String withIcon(String category) {
        if (category == null) return DEFAULT_ICON + " Khác";
        return getIcon(category) + " " + category;
    }
}
