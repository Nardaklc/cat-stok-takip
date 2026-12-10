package catstok.ui;

import javax.swing.*;
import java.awt.*;

final class Tema {

    static final Color ZEMIN = new Color(19, 28, 49);
    static final Color YAN = new Color(15, 23, 42);
    static final Color KART = new Color(30, 41, 59);
    static final Color CIZGI = new Color(51, 65, 85);
    static final Color SECIM = new Color(45, 60, 85);
    static final Color YAZI = new Color(226, 232, 240);
    static final Color SOLUK = new Color(148, 163, 184);

    static final Color YESIL = new Color(16, 185, 129);
    static final Color MAVI = new Color(59, 130, 246);
    static final Color TURUNCU = new Color(245, 158, 11);
    static final Color KIRMIZI = new Color(239, 68, 68);
    static final Color GRI = new Color(55, 65, 81);

    static final String FONT = "Segoe UI";

    private Tema() {
    }

    static Font font(int stil, int boyut) {
        return new Font(FONT, stil, boyut);
    }

    static JButton buton(String yazi, Color renk) {
        return new YuvarlakButon(yazi, renk);
    }

    static class YuvarlakButon extends JButton {
        private final Color renk;

        YuvarlakButon(String yazi, Color renk) {
            super(yazi);
            this.renk = renk;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(font(Font.BOLD, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(260, 36));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = getModel().isPressed() ? renk.darker()
                    : getModel().isRollover() ? renk.brighter() : renk;
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class YuvarlakPanel extends JPanel {
        private final int yaricap;

        YuvarlakPanel(LayoutManager duzen, int yaricap) {
            super(duzen);
            this.yaricap = yaricap;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(KART);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yaricap, yaricap);
            g2.setColor(CIZGI);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yaricap, yaricap);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
