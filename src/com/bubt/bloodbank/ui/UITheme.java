package com.bubt.bloodbank.ui;

import javax.swing.JButton;
import javax.swing.JTable;
import java.awt.Color;
import java.awt.Font;

public class UITheme {
    // নতুন আধুনিক SaaS থিম কালারসমূহ
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);       // Deep Slate Navy
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);
    public static final Color MAIN_BG = new Color(241, 245, 249);         // Soft SaaS Gray
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(226, 232, 240);

    public static final Color BRAND_RED = new Color(220, 38, 38);         // Crimson Red
    public static final Color PRIMARY_BLUE = new Color(37, 99, 235);      // Modern Royal Blue
    public static final Color SUCCESS_GREEN = new Color(22, 163, 74);     // Emerald Green
    public static final Color SUCCESS_BG = new Color(220, 252, 231);
    public static final Color WARNING_AMBER = new Color(217, 119, 6);
    public static final Color WARNING_BG = new Color(254, 243, 199);

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    // নতুন ফন্টসমূহ
    public static final Font FONT_BRAND = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    // =========================================================================
    // পুরনো প্যানেলগুলোর জন্য Backward-Compatible Aliases
    // =========================================================================
    public static final Color BG_LIGHT = MAIN_BG;
    public static final Color CARD_WHITE = CARD_BG;
    public static final Color TEXT_DARK = TEXT_PRIMARY;
    public static final Color TEXT_GRAY = TEXT_MUTED;
    public static final Color PRIMARY_RED = BRAND_RED;
    public static final Color DARK_SIDEBAR = SIDEBAR_BG;
    public static final Color ACCENT_BLUE = PRIMARY_BLUE;
    public static final Color ACCENT_GREEN = SUCCESS_GREEN;
    public static final Color ACCENT_AMBER = WARNING_AMBER;
    public static final Color ACCENT_RED = BRAND_RED;
    public static final Color WARNING_ORANGE = WARNING_AMBER;
    public static final Color BORDER_GRAY = BORDER_COLOR;

    public static final Font TITLE_FONT = FONT_TITLE;
    public static final Font SUBTITLE_FONT = FONT_SUBTITLE;
    public static final Font HEADER_FONT = FONT_BRAND;
    public static final Font BODY_FONT = FONT_BODY;
    public static final Font BOLD_FONT = FONT_BOLD;
    public static final Font SMALL_FONT = FONT_SMALL;

    public static JButton createActionButton(String text, Color bg) {
        return ModernComponents.createButton(text, bg, Color.WHITE);
    }

    public static void styleTable(JTable table) {
        ModernComponents.styleTable(table);
    }
}