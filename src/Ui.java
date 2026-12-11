import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Cyberpunk colors and custom-painted Swing components. */
final class Ui {
    static final Color BACKGROUND = new Color(10, 10, 14);
    static final Color CARD = new Color(22, 22, 30);
    static final Color TRACK = new Color(68, 68, 80);
    static final Color TEXT = new Color(235, 240, 245);
    static final Color MUTED = new Color(140, 146, 160);
    static final Color YELLOW = new Color(252, 238, 10);
    static final Color CYAN = new Color(0, 240, 255);
    static final Color RED = new Color(255, 0, 60);
    static final Color ORANGE = new Color(255, 138, 0);
    static final Color GREEN = new Color(57, 255, 20);

    private Ui() {
    }

    static Font font(int style, int size) {
        return new Font("Bahnschrift", style, size);
    }

    static JLabel label(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    /** The padlock as an image, for the window and taskbar. */
    static BufferedImage appIcon(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.scale(size / (double) LockIcon.SIZE, size / (double) LockIcon.SIZE);
        new LockIcon().paintIcon(null, g2, 0, 0);
        g2.dispose();
        return image;
    }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    /** A rectangle with the top-right and bottom-left corners sliced off. */
    private static Polygon cutCorners(int x, int y, int width, int height, int cut) {
        return new Polygon(
                new int[] {x, x + width - cut, x + width, x + width, x + cut, x},
                new int[] {y, y, y + cut, y + height, y + height, y + height - cut},
                6);
    }

    /** A label that can glitch for a moment: split colors and shifted slices. */
    static final class GlitchLabel extends JLabel {
        private static final long serialVersionUID = 1L;
        private static final int FRAMES = 18;
        private final transient Random random = new Random();
        private final Timer timer;
        private int framesLeft;

        GlitchLabel(String text, int style, int size, Color color) {
            super(text);
            setFont(Ui.font(style, size));
            setForeground(color);
            timer = new Timer(45, e -> {
                framesLeft--;
                if (framesLeft <= 0) {
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
        }

        void glitch() {
            framesLeft = FRAMES;
            timer.restart();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (framesLeft <= 0) {
                super.paintComponent(g);
                return;
            }
            Graphics2D g2 = smooth(g);
            g2.setFont(getFont());
            FontMetrics metrics = g2.getFontMetrics();
            int baseline = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            int shift = 2 + random.nextInt(5);

            // color ghosts to each side, then the real text slightly jittered
            g2.setColor(CYAN);
            g2.drawString(getText(), -shift, baseline);
            g2.setColor(RED);
            g2.drawString(getText(), shift, baseline);
            g2.setColor(getForeground());
            g2.drawString(getText(), random.nextInt(3) - 1, baseline);

            // tear one horizontal slice out of place
            int sliceY = random.nextInt(Math.max(1, getHeight() - 6));
            g2.clipRect(0, sliceY, getWidth(), 6);
            g2.setColor(BACKGROUND);
            g2.fillRect(0, sliceY, getWidth(), 6);
            g2.setColor(CYAN);
            g2.drawString(getText(), random.nextInt(21) - 10, baseline);
            g2.dispose();
        }
    }

    /** A panel with cut corners and a thin neon outline. */
    static final class Card extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int CUT = 14;
        private Color outline = TRACK;

        Card(int padY, int padX) {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(padY, padX, padY, padX));
        }

        void setOutline(Color color) {
            outline = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            Polygon shape = cutCorners(0, 0, getWidth() - 1, getHeight() - 1, CUT);
            g2.setColor(CARD);
            g2.fillPolygon(shape);
            g2.setColor(outline);
            g2.drawPolygon(shape);
            // yellow tab on the left edge
            g2.setColor(YELLOW);
            g2.fillRect(0, 0, 4, 22);
            g2.dispose();
        }
    }

    /** A bar of slanted segments, one per point of the score. */
    static final class Meter extends JComponent {
        private static final long serialVersionUID = 1L;
        private static final int GAP = 4;
        private static final int SLANT = 8;
        private final int segments;
        private int filled;
        private Color color = TRACK;

        Meter(int segments) {
            this.segments = segments;
            setPreferredSize(new Dimension(300, 14));
        }

        void show(int filledSegments, Color fillColor) {
            filled = filledSegments;
            color = fillColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            double width = (getWidth() - SLANT - GAP * (segments - 1)) / (double) segments;
            for (int i = 0; i < segments; i++) {
                int left = (int) Math.round(i * (width + GAP));
                int right = left + (int) width;
                g2.setColor(i < filled ? color : TRACK);
                g2.fillPolygon(
                        new int[] {left + SLANT, right + SLANT, right, left},
                        new int[] {0, 0, getHeight(), getHeight()},
                        4);
            }
            g2.dispose();
        }
    }

    /** Square tick box: filled cyan when a rule is met, empty when not. */
    static final class CheckIcon implements Icon {
        private static final int SIZE = 18;
        private final boolean met;

        CheckIcon(boolean met) {
            this.met = met;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = smooth(g);
            g2.setStroke(new BasicStroke(2f));
            if (met) {
                g2.setColor(CYAN);
                g2.fillPolygon(cutCorners(x, y, SIZE, SIZE, 5));
                g2.setColor(BACKGROUND);
                g2.drawPolyline(new int[] {x + 4, x + 8, x + 14},
                        new int[] {y + 9, y + 13, y + 5}, 3);
            } else {
                g2.setColor(TRACK);
                g2.drawPolygon(cutCorners(x + 1, y + 1, SIZE - 2, SIZE - 2, 5));
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }
    }

    /** Padlock drawn with shapes, so no image file is needed. */
    static final class LockIcon implements Icon {
        private static final int SIZE = 48;

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = smooth(g);
            g2.setColor(YELLOW);
            g2.fillPolygon(cutCorners(x, y, SIZE, SIZE, 12));
            g2.setColor(BACKGROUND);
            g2.setStroke(new BasicStroke(3f));
            g2.drawArc(x + 17, y + 11, 14, 18, 0, 180);
            g2.drawLine(x + 17, y + 20, x + 17, y + 23);
            g2.drawLine(x + 31, y + 20, x + 31, y + 23);
            g2.fillRect(x + 13, y + 22, 22, 16);
            g2.setColor(YELLOW);
            g2.fillRect(x + 22, y + 27, 4, 6);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }
    }
}
