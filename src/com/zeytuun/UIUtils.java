package com.zeytuun;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class UIUtils {
    // Theme Colors
    public static final Color BG_DARKEST = new Color(24, 26, 31);
    public static final Color BG_MEDIUM = new Color(33, 37, 43);
    public static final Color BG_LIGHT = new Color(44, 49, 60);
    
    public static final Color ACCENT_OLIVE = new Color(130, 159, 83);
    public static final Color ACCENT_HOVER = new Color(148, 180, 95);
    public static final Color ACCENT_DARK = new Color(91, 112, 58);
    
    public static final Color TEXT_MAIN = new Color(171, 178, 191);
    public static final Color TEXT_BRIGHT = Color.WHITE;
    public static final Color TEXT_DIM = new Color(92, 99, 112);
    public static final Color BORDER_COLOR = new Color(62, 68, 82);
    
    public static final Color COLOR_DANGER = new Color(224, 108, 117);
    public static final Color COLOR_DANGER_HOVER = new Color(240, 120, 130);
    
    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    
    // Custom Buttons
    public static class ModernButton extends JButton {
        private Color normalBg;
        private Color hoverBg;
        private Color pressedBg;
        private boolean isOver = false;
        private boolean isPressed = false;
        private int cornerRadius = 12;

        public ModernButton(String text) {
            this(text, ACCENT_OLIVE, ACCENT_HOVER, ACCENT_DARK);
        }

        public ModernButton(String text, Color bg, Color hover, Color pressed) {
            super(text);
            this.normalBg = bg;
            this.hoverBg = hover;
            this.pressedBg = pressed;
            
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { isOver = true; repaint(); }
                public void mouseExited(java.awt.event.MouseEvent e) { isOver = false; repaint(); }
                public void mousePressed(java.awt.event.MouseEvent e) { isPressed = true; repaint(); }
                public void mouseReleased(java.awt.event.MouseEvent e) { isPressed = false; repaint(); }
            });
        }

        public void setCornerRadius(int radius) {
            this.cornerRadius = radius;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (isPressed) {
                g2.setColor(pressedBg);
            } else if (isOver) {
                g2.setColor(hoverBg);
            } else {
                g2.setColor(normalBg);
            }
            
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
            
            // Draw text
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(getForeground());
            g2.setFont(getFont());
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    // Custom Rounded Panels
    public static class RoundedPanel extends JPanel {
        private Color bgColor;
        private int cornerRadius = 15;
        private Color borderColor = null;
        private int borderWidth = 1;

        public RoundedPanel(int radius, Color bg) {
            super();
            this.cornerRadius = radius;
            this.bgColor = bg;
            setOpaque(false);
        }

        public RoundedPanel(int radius, Color bg, Color border, int borderW) {
            this(radius, bg);
            this.borderColor = border;
            this.borderWidth = borderW;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
            
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(borderWidth));
                g2.drawRoundRect(borderWidth/2, borderWidth/2, getWidth() - borderWidth, getHeight() - borderWidth, cornerRadius, cornerRadius);
            }
            g2.dispose();
        }
    }

    // Text Fields
    public static class DarkTextField extends JTextField {
        public DarkTextField(int columns) {
            super(columns);
            init();
        }

        public DarkTextField(String placeholder) {
            super();
            init();
        }

        private void init() {
            setCaretColor(Color.WHITE);
            setForeground(Color.WHITE);
            setBackground(BG_LIGHT);
            setFont(FONT_BODY);
            Border line = BorderFactory.createLineBorder(BORDER_COLOR, 1, true);
            Border pad = BorderFactory.createEmptyBorder(8, 12, 8, 12);
            setBorder(BorderFactory.createCompoundBorder(line, pad));
        }
    }

    // Password Fields
    public static class DarkPasswordField extends JPasswordField {
        public DarkPasswordField(int columns) {
            super(columns);
            setCaretColor(Color.WHITE);
            setForeground(Color.WHITE);
            setBackground(BG_LIGHT);
            setFont(FONT_BODY);
            Border line = BorderFactory.createLineBorder(BORDER_COLOR, 1, true);
            Border pad = BorderFactory.createEmptyBorder(8, 12, 8, 12);
            setBorder(BorderFactory.createCompoundBorder(line, pad));
        }
    }

    // JTable styling
    public static void styleTable(JTable table) {
        table.setBackground(BG_MEDIUM);
        table.setForeground(TEXT_BRIGHT);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(ACCENT_DARK);
        table.setSelectionForeground(TEXT_BRIGHT);
        table.setFont(FONT_BODY);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        
        // Header Custom Renderer
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_HEADER);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setBackground(BG_DARKEST);
                setForeground(TEXT_BRIGHT);
                setFont(FONT_HEADER);
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER_COLOR));
                setHorizontalAlignment(JLabel.CENTER);
                return this;
            }
        });
        
        // Custom Cell Renderers for Theme and Selection States
        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (s) {
                    comp.setBackground(ACCENT_DARK);
                    comp.setForeground(TEXT_BRIGHT);
                } else {
                    comp.setBackground(BG_MEDIUM);
                    comp.setForeground(TEXT_BRIGHT);
                }
                if (comp instanceof JLabel) {
                    ((JLabel) comp).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                return comp;
            }
        };
        table.setDefaultRenderer(Object.class, defaultRenderer);
        table.setDefaultRenderer(String.class, defaultRenderer);

        table.setDefaultRenderer(Double.class, new DefaultTableCellRenderer() {
            { setHorizontalAlignment(JLabel.RIGHT); }
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (s) {
                    comp.setBackground(ACCENT_DARK);
                    comp.setForeground(TEXT_BRIGHT);
                } else {
                    comp.setBackground(BG_MEDIUM);
                    comp.setForeground(TEXT_BRIGHT);
                }
                if (comp instanceof JLabel) {
                    ((JLabel) comp).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                if (v instanceof Double) {
                    setText(String.format("$%.2f", (Double)v));
                }
                return comp;
            }
        });

        table.setDefaultRenderer(Integer.class, new DefaultTableCellRenderer() {
            { setHorizontalAlignment(JLabel.CENTER); }
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (s) {
                    comp.setBackground(ACCENT_DARK);
                    comp.setForeground(TEXT_BRIGHT);
                } else {
                    comp.setBackground(BG_MEDIUM);
                    comp.setForeground(TEXT_BRIGHT);
                }
                if (comp instanceof JLabel) {
                    ((JLabel) comp).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                return comp;
            }
        });
    }

    // Custom labels
    public static JLabel createLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    // Style ComboBoxes for high contrast readability
    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(Color.BLACK);
        comboBox.setFont(FONT_BODY);
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (isSelected) {
                    setBackground(ACCENT_DARK);
                    setForeground(TEXT_BRIGHT);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(Color.BLACK);
                }
                return this;
            }
        });
    }
}
