package com.calculator.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class DisplayPanel extends JPanel {

    private final JLabel exprLabel;
    private final JLabel resultLabel;
    private final JLabel modeIndicatorLabel;
    private final JLabel memoryIndicatorLabel;

    public DisplayPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(12, 16, 12, 16));

        // Top sub-panel for indicators & expression
        JPanel topPanel = new JPanel(new BorderLayout(8, 0));
        topPanel.setOpaque(false);

        // Indicator badges (DEG/RAD and M)
        JPanel indicatorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        indicatorPanel.setOpaque(false);

        modeIndicatorLabel = new JLabel("DEG");
        modeIndicatorLabel.setFont(Theme.FONT_SMALL);
        modeIndicatorLabel.setForeground(Theme.getTextAccent());

        memoryIndicatorLabel = new JLabel("");
        memoryIndicatorLabel.setFont(Theme.FONT_SMALL);
        memoryIndicatorLabel.setForeground(Theme.getTextSecondary());

        indicatorPanel.add(modeIndicatorLabel);
        indicatorPanel.add(memoryIndicatorLabel);
        topPanel.add(indicatorPanel, BorderLayout.WEST);

        // Expression label
        exprLabel = new JLabel(" ");
        exprLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        exprLabel.setFont(Theme.FONT_DISPLAY_EXPR);
        exprLabel.setForeground(Theme.getTextSecondary());
        topPanel.add(exprLabel, BorderLayout.CENTER);

        // Result label (large)
        resultLabel = new JLabel("0");
        resultLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        resultLabel.setFont(Theme.FONT_DISPLAY_MAIN);
        resultLabel.setForeground(Theme.getTextPrimary());

        add(topPanel, BorderLayout.NORTH);
        add(resultLabel, BorderLayout.CENTER);

        // Click on result to copy to clipboard tooltip / popup
        setToolTipText("Click to copy result to clipboard");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String text = resultLabel.getText();
                if (!text.isEmpty() && !text.equals("Error") && !text.equals("0")) {
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
                    showCopiedFeedback();
                }
            }
        });
    }

    public void setExpression(String expr) {
        exprLabel.setText(expr.isEmpty() ? " " : expr);
    }

    public String getExpression() {
        return exprLabel.getText().trim();
    }

    public void setResult(String result) {
        // Auto-scale font if result length is large
        if (result.length() > 14) {
            resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        } else if (result.length() > 9) {
            resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        } else {
            resultLabel.setFont(Theme.FONT_DISPLAY_MAIN);
        }
        resultLabel.setText(result);
    }

    public String getResult() {
        return resultLabel.getText();
    }

    public void setAngleMode(boolean isDegrees) {
        modeIndicatorLabel.setText(isDegrees ? "DEG" : "RAD");
    }

    public void setMemoryActive(boolean active) {
        memoryIndicatorLabel.setText(active ? "M" : "");
    }

    public void updateTheme() {
        exprLabel.setForeground(Theme.getTextSecondary());
        resultLabel.setForeground(Theme.getTextPrimary());
        modeIndicatorLabel.setForeground(Theme.getTextAccent());
        memoryIndicatorLabel.setForeground(Theme.getTextSecondary());
        repaint();
    }

    private void showCopiedFeedback() {
        String prev = exprLabel.getText();
        exprLabel.setText("Copied to clipboard!");
        Timer t = new Timer(1200, evt -> exprLabel.setText(prev));
        t.setRepeats(false);
        t.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        Shape shape = new RoundRectangle2D.Float(0, 0, width, height, 16, 16);
        g2.setColor(Theme.getDisplayBg());
        g2.fill(shape);

        g2.setColor(Theme.getBorderColor());
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(shape);

        g2.dispose();
        super.paintComponent(g);
    }
}
