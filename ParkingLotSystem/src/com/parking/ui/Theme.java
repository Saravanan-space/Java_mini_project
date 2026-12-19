package com.parking.ui;

import java.awt.Color;
import java.awt.Font;

/**
 * Centralized UI theme constants for consistent visual hierarchy across Swing screens.
 */
public final class Theme {
    public static final Color BG_APP = new Color(241, 245, 249);          // Slate-100
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_HEADER = new Color(15, 23, 42);          // Slate-900
    public static final Color BG_SUBHEADER = new Color(30, 41, 59);       // Slate-800
    public static final Color BORDER_LIGHT = new Color(203, 213, 225);    // Slate-300

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color TEXT_WHITE = Color.WHITE;

    public static final Color ACCENT_BLUE = new Color(37, 99, 235);       // Blue-600
    public static final Color ACCENT_BLUE_DARK = new Color(29, 78, 216);  // Blue-700
    public static final Color ACCENT_EV = new Color(2, 132, 199);         // Sky-600

    public static final Color STATUS_AVAILABLE_BG = new Color(220, 252, 231);   // Green-100
    public static final Color STATUS_AVAILABLE_BORDER = new Color(22, 163, 74); // Green-600
    public static final Color STATUS_AVAILABLE_TEXT = new Color(21, 128, 61);

    public static final Color STATUS_OCCUPIED_BG = new Color(254, 226, 226);    // Red-100
    public static final Color STATUS_OCCUPIED_BORDER = new Color(220, 38, 38);  // Red-600
    public static final Color STATUS_OCCUPIED_TEXT = new Color(185, 28, 28);

    public static final Color STATUS_MAINT_BG = new Color(254, 243, 199);       // Amber-100
    public static final Color STATUS_MAINT_BORDER = new Color(217, 119, 6);     // Amber-600
    public static final Color STATUS_MAINT_TEXT = new Color(180, 83, 9);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_KPI_VALUE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SLOT_ID = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private Theme() {
    }
}
