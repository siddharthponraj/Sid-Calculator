package com.calculator.ui.components;

import com.calculator.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class ModernButton extends JButton {

    public enum ButtonType {
        NUMBER,
        OPERATOR,
        ACCENT,
        CLEAR,
        FUNCTION,
        SECONDARY
    }

    private final ButtonType type;
    private boolean isHovered = false;
    private boolean isPressed = false;
    private int cornerRadius = 14;

    public ModernButton(String text, ButtonType type) {
        super(text);
        this.type = type;
        init();
    }

    public ModernButton(String text, ButtonType type, int cornerRadius) {
        super(text);
        this.type = type;
        this.cornerRadius = cornerRadius;
        init();
    }

    private void init() {
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        switch (type) {
            case NUMBER:
                setFont(Theme.FONT_BTN_NUM);
                break;
            case OPERATOR:
            case ACCENT:
            case CLEAR:
                setFont(Theme.FONT_BTN_OP);
                break;
            case FUNCTION:
            case SECONDARY:
                setFont(Theme.FONT_BTN_SCI);
                break;
        }

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    public ButtonType getType() {
        return type;
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    private Timer flashTimer;

    public void triggerPressAnimation() {
        if (flashTimer != null && flashTimer.isRunning()) {
            flashTimer.stop();
        }
        isPressed = true;
        repaint();

        flashTimer = new Timer(130, e -> {
            isPressed = false;
            repaint();
        });
        flashTimer.setRepeats(false);
        flashTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        Color bgColor;
        Color textColor;

        switch (type) {
            case ACCENT:
                bgColor = isPressed ? Theme.getBtnAccentHover().darker() : 
                          isHovered ? Theme.getBtnAccentHover() : Theme.getBtnAccentBg();
                textColor = Color.WHITE;
                break;
            case CLEAR:
                bgColor = isPressed ? Theme.getBtnClearHover().darker() : 
                          isHovered ? Theme.getBtnClearHover() : Theme.getBtnClearBg();
                textColor = Color.WHITE;
                break;
            case OPERATOR:
                bgColor = isPressed ? Theme.getBtnOpHover().darker() : 
                          isHovered ? Theme.getBtnOpHover() : Theme.getBtnOpBg();
                textColor = Theme.getTextAccent();
                break;
            case FUNCTION:
            case SECONDARY:
                bgColor = isPressed ? Theme.getBtnOpHover().darker() : 
                          isHovered ? Theme.getBtnOpHover() : Theme.getBtnOpBg();
                textColor = Theme.getTextSecondary();
                break;
            case NUMBER:
            default:
                bgColor = isPressed ? Theme.getBtnNumHover().darker() : 
                          isHovered ? Theme.getBtnNumHover() : Theme.getBtnNumBg();
                textColor = Theme.getTextPrimary();
                break;
        }

        // Draw border outline with solid crisp definition
        Shape shape = new RoundRectangle2D.Float(1, 1, width - 2, height - 2, cornerRadius, cornerRadius);
        g2.setColor(bgColor);
        g2.fill(shape);

        // Draw crisp border
        g2.setColor(Theme.getBorderColor());
        g2.setStroke(new BasicStroke(1.1f));
        g2.draw(shape);

        // Draw Text
        g2.setColor(textColor);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(getText());
        int textHeight = fm.getAscent();
        int x = (width - textWidth) / 2;
        int y = (height + textHeight) / 2 - 3;

        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
