package com.bubt.bloodbank.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class UITheme {
    public static final Color PRIMARY_RED = new Color(220, 38, 38);
    public static final Color PRIMARY_RED_DARK = new Color(185, 28, 28);
    public static final Color DARK_SIDEBAR = new Color(15, 23, 42);
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);
    public static final Color BG_LIGHT = new Color(241, 245, 249);
    public static final Color CARD_WHITE = Color.WHITE;
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);
    public static final Color TEXT_DARK = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    public static final Color ACCENT_GREEN = new Color(22, 163, 74);
    public static final Color ACCENT_BLUE = new Color(37, 99, 235);
    public static final Color ACCENT_AMBER = new Color(217, 119, 6);

    public static final Font HERO_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 19);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 13);

    public static JButton createActionButton(String text, Color bgColor) {
        JButton btn = new ModernComponents.RoundedButton(text, bgColor);
        btn.setFont(BOLD_FONT);
        btn.setForeground(Color.WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));

        Color hoverColor = bgColor.darker();
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });
        return btn;
    }

    public static void styleTable(JTable table) {
        table.setFont(REGULAR_FONT);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_LIGHT);
        table.setSelectionBackground(new Color(254, 226, 226));
        table.setSelectionForeground(TEXT_DARK);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(BOLD_FONT);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new java.awt.Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_LIGHT));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                cell.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

                if (!isSelected) {
                    cell.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    cell.setForeground(TEXT_DARK);
                }

                String text = val != null ? val.toString() : "";
                if ("Available".equalsIgnoreCase(text) || "Approved".equalsIgnoreCase(text)) {
                    cell.setForeground(ACCENT_GREEN);
                    cell.setFont(BOLD_FONT);
                } else if ("Out of Stock".equalsIgnoreCase(text) || "Rejected".equalsIgnoreCase(text)) {
                    cell.setForeground(PRIMARY_RED);
                    cell.setFont(BOLD_FONT);
                } else if ("Pending".equalsIgnoreCase(text)) {
                    cell.setForeground(ACCENT_AMBER);
                    cell.setFont(BOLD_FONT);
                } else {
                    cell.setFont(REGULAR_FONT);
                }

                if (col == 0) {
                    cell.setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    cell.setHorizontalAlignment(SwingConstants.LEFT);
                }
                return cell;
            }
        });
    }
}