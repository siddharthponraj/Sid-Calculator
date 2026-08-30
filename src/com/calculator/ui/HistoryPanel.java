package com.calculator.ui;

import com.calculator.model.CalculationHistory;
import com.calculator.model.HistoryItem;
import com.calculator.ui.components.ModernButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.function.Consumer;

public class HistoryPanel extends JPanel implements CalculationHistory.HistoryChangeListener {

    private final CalculationHistory history;
    private final Consumer<HistoryItem> onItemClick;
    private final JPanel listContainer;
    private final JScrollPane scrollPane;
    private final ModernButton clearBtn;

    public HistoryPanel(CalculationHistory history, Consumer<HistoryItem> onItemClick) {
        this.history = history;
        this.onItemClick = onItemClick;
        this.history.addListener(this);

        setLayout(new BorderLayout(0, 10));
        setOpaque(false);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("History");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.getTextPrimary());
        headerPanel.add(titleLabel, BorderLayout.WEST);

        clearBtn = new ModernButton("Clear", ModernButton.ButtonType.CLEAR, 10);
        clearBtn.setPreferredSize(new Dimension(65, 26));
        clearBtn.setFont(Theme.FONT_SMALL);
        clearBtn.addActionListener(e -> history.clear());
        headerPanel.add(clearBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // List container
        listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setOpaque(false);

        scrollPane = new JScrollPane(listContainer);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);

        add(scrollPane, BorderLayout.CENTER);

        refreshList();
    }

    @Override
    public void onHistoryChanged() {
        refreshList();
    }

    private void refreshList() {
        listContainer.removeAll();
        List<HistoryItem> items = history.getItems();

        if (items.isEmpty()) {
            JLabel emptyLabel = new JLabel("No calculations yet");
            emptyLabel.setFont(Theme.FONT_SMALL);
            emptyLabel.setForeground(Theme.getTextSecondary());
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            emptyLabel.setBorder(new EmptyBorder(40, 0, 0, 0));
            listContainer.add(emptyLabel);
        } else {
            for (HistoryItem item : items) {
                JPanel itemCard = createItemCard(item);
                listContainer.add(itemCard);
                listContainer.add(Box.createVerticalStrut(8));
            }
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    private JPanel createItemCard(HistoryItem item) {
        JPanel card = new JPanel() {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (onItemClick != null) {
                            onItemClick.accept(item);
                        }
                    }
                });
                setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = hovered ? Theme.getBtnOpHover() : Theme.getBtnOpBg();
                Shape shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(bg);
                g2.fill(shape);
                g2.setColor(Theme.getBorderColor());
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(shape);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        card.setLayout(new BorderLayout(4, 4));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(8, 10, 8, 10));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JLabel exprLbl = new JLabel(item.getExpression());
        exprLbl.setFont(Theme.FONT_SMALL);
        exprLbl.setForeground(Theme.getTextSecondary());

        JLabel resLbl = new JLabel("= " + item.getResult());
        resLbl.setFont(Theme.FONT_TITLE);
        resLbl.setForeground(Theme.getTextPrimary());

        JLabel timeLbl = new JLabel(item.getFormattedTime());
        timeLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        timeLbl.setForeground(Theme.getTextSecondary());

        card.add(exprLbl, BorderLayout.NORTH);
        card.add(resLbl, BorderLayout.CENTER);
        card.add(timeLbl, BorderLayout.EAST);

        return card;
    }

    public void updateTheme() {
        refreshList();
        repaint();
    }
}
