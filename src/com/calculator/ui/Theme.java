package com.calculator.ui;

import java.awt.*;

public class Theme {
    public enum Mode {
        DARK, LIGHT
    }

    // Default to Light Mode as requested
    private static Mode currentMode = Mode.LIGHT;

    // Dark Theme Colors
    public static final Color DARK_BG = new Color(24, 24, 28);
    public static final Color DARK_DISPLAY_BG = new Color(18, 18, 22);
    public static final Color DARK_PANEL_BG = new Color(28, 28, 34);
    public static final Color DARK_BTN_NUM_BG = new Color(38, 38, 46);
    public static final Color DARK_BTN_NUM_HOVER = new Color(52, 52, 64);
    public static final Color DARK_BTN_OP_BG = new Color(46, 46, 58);
    public static final Color DARK_BTN_OP_HOVER = new Color(64, 64, 78);
    public static final Color DARK_BTN_ACCENT_BG = new Color(99, 102, 241); // Indigo accent
    public static final Color DARK_BTN_ACCENT_HOVER = new Color(129, 140, 248);
    public static final Color DARK_BTN_CLEAR_BG = new Color(225, 29, 72); // Rose
    public static final Color DARK_BTN_CLEAR_HOVER = new Color(244, 63, 94);
    public static final Color DARK_TEXT_PRIMARY = new Color(248, 250, 252);
    public static final Color DARK_TEXT_SECONDARY = new Color(203, 213, 225);
    public static final Color DARK_TEXT_ACCENT = new Color(129, 140, 248);
    public static final Color DARK_BORDER = new Color(55, 55, 68);

    // High-Contrast Light Theme Colors
    public static final Color LIGHT_BG = new Color(241, 245, 249);
    public static final Color LIGHT_DISPLAY_BG = new Color(255, 255, 255);
    public static final Color LIGHT_PANEL_BG = new Color(235, 240, 245);
    public static final Color LIGHT_BTN_NUM_BG = new Color(255, 255, 255);
    public static final Color LIGHT_BTN_NUM_HOVER = new Color(241, 245, 249);
    public static final Color LIGHT_BTN_OP_BG = new Color(238, 242, 255);
    public static final Color LIGHT_BTN_OP_HOVER = new Color(224, 231, 255);
    public static final Color LIGHT_BTN_ACCENT_BG = new Color(79, 70, 229);
    public static final Color LIGHT_BTN_ACCENT_HOVER = new Color(67, 56, 202);
    public static final Color LIGHT_BTN_CLEAR_BG = new Color(225, 29, 72);
    public static final Color LIGHT_BTN_CLEAR_HOVER = new Color(190, 18, 60);
    public static final Color LIGHT_TEXT_PRIMARY = new Color(15, 23, 42);       // Deep Dark Slate #0F172A
    public static final Color LIGHT_TEXT_SECONDARY = new Color(30, 41, 59);     // High-contrast dark Slate #1E293B
    public static final Color LIGHT_TEXT_ACCENT = new Color(67, 56, 202);      // Rich Bold Indigo #4338CA
    public static final Color LIGHT_BORDER = new Color(203, 213, 225);          // Crisp Slate Border #CBD5E1

    // Typography
    public static final Font FONT_DISPLAY_MAIN = new Font("Segoe UI", Font.BOLD, 36);
    public static final Font FONT_DISPLAY_EXPR = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BTN_NUM = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_BTN_OP = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_BTN_SCI = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 15);

    public static Mode getMode() {
        return currentMode;
    }

    public static void setMode(Mode mode) {
        currentMode = mode;
    }

    public static Color getBg() {
        return currentMode == Mode.DARK ? DARK_BG : LIGHT_BG;
    }

    public static Color getDisplayBg() {
        return currentMode == Mode.DARK ? DARK_DISPLAY_BG : LIGHT_DISPLAY_BG;
    }

    public static Color getPanelBg() {
        return currentMode == Mode.DARK ? DARK_PANEL_BG : LIGHT_PANEL_BG;
    }

    public static Color getBtnNumBg() {
        return currentMode == Mode.DARK ? DARK_BTN_NUM_BG : LIGHT_BTN_NUM_BG;
    }

    public static Color getBtnNumHover() {
        return currentMode == Mode.DARK ? DARK_BTN_NUM_HOVER : LIGHT_BTN_NUM_HOVER;
    }

    public static Color getBtnOpBg() {
        return currentMode == Mode.DARK ? DARK_BTN_OP_BG : LIGHT_BTN_OP_BG;
    }

    public static Color getBtnOpHover() {
        return currentMode == Mode.DARK ? DARK_BTN_OP_HOVER : LIGHT_BTN_OP_HOVER;
    }

    public static Color getBtnAccentBg() {
        return currentMode == Mode.DARK ? DARK_BTN_ACCENT_BG : LIGHT_BTN_ACCENT_BG;
    }

    public static Color getBtnAccentHover() {
        return currentMode == Mode.DARK ? DARK_BTN_ACCENT_HOVER : LIGHT_BTN_ACCENT_HOVER;
    }

    public static Color getBtnClearBg() {
        return currentMode == Mode.DARK ? DARK_BTN_CLEAR_BG : LIGHT_BTN_CLEAR_BG;
    }

    public static Color getBtnClearHover() {
        return currentMode == Mode.DARK ? DARK_BTN_CLEAR_HOVER : LIGHT_BTN_CLEAR_HOVER;
    }

    public static Color getTextPrimary() {
        return currentMode == Mode.DARK ? DARK_TEXT_PRIMARY : LIGHT_TEXT_PRIMARY;
    }

    public static Color getTextSecondary() {
        return currentMode == Mode.DARK ? DARK_TEXT_SECONDARY : LIGHT_TEXT_SECONDARY;
    }

    public static Color getTextAccent() {
        return currentMode == Mode.DARK ? DARK_TEXT_ACCENT : LIGHT_TEXT_ACCENT;
    }

    public static Color getBorderColor() {
        return currentMode == Mode.DARK ? DARK_BORDER : LIGHT_BORDER;
    }
}
