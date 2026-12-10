package model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

public class TrashItem {

    //Sabitler
    public static final String ALPHABET = "ABCÇDEFGĞHIİJKLMNOÖPRSŞTUÜVYZ";
    public static final int MAX_OFFSET = 2;                                     // izin verilen en fazla ayar adımı 
    public static final int THROW_TICKS = 30;                                   //fırlatma animasyonunun toplam süresi

    private int x;
    private int y;
    private int width;
    private int height;
    private String label;
    private TrashType type;
    private boolean target;
    private boolean collected;
    private String kind;
    private int value;
    private int offset;
    private boolean highlight;
    private int animTicks;
    private int fromX;
    private int fromY;

    public TrashItem(int x, int y, String label, TrashType type, boolean target, String kind, int value) {
        this.x = x;
        this.y = y;
        this.label = label;
        this.type = type;
        this.target = target;
        this.kind = kind;
        this.value = value;

        this.offset = 0;
        this.animTicks = THROW_TICKS;
        this.collected = false;
        this.highlight = false;
        this.width = Math.max(40, label.length() * 12 + 16);
        this.height = 36;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public String getLabel() {
        return label;
    }

    public TrashType getType() {
        return type;
    }

    public String getKind() {
        return kind;
    }

    public int getValue() {
        return value;
    }

    public boolean isTarget() {
        return target;
    }

    public boolean isCollected() {
        return collected;
    }

    public void setCollected(boolean collected) {
        this.collected = collected;
    }

    public void setHighlight(boolean highlight) {
        this.highlight = highlight;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    // Q ve E ayarlama kontrol ve güncelleme
    public boolean canAdjust(int delta) {
        if (!kind.equals("NUMBER") && !kind.equals("LETTER")) {
            return false;
        }

        if (Math.abs(offset + delta) > MAX_OFFSET) {
            return false;
        }

        if (kind.equalsIgnoreCase("NUMBER")) {
            if (value + delta < 1) {
                return false;
            }
        }

        if (kind.equals("LETTER")) {
            int idx = ALPHABET.indexOf(label);
            int newIndex = idx + delta;
            if (idx < 0 || newIndex < 0 || newIndex >= ALPHABET.length()) {
                return false;
            }
        }
        return true;
    }

    public void adjust(int delta) {

        if (!canAdjust(delta)) {
            return;
        }
        
        offset += delta;
        if (kind.equals("NUMBER")) {
            value += delta;
            label = "" + value;
        } else if (kind.equals("LETTER")) {
            int newIndex = ALPHABET.indexOf(label) + delta;
            label = "" + ALPHABET.charAt(newIndex);
        }

        width = Math.max(40, label.length() * 12 + 16);
    }

    // Fırlatma Animasyonu
    public void startThrow(int fromX, int fromY) {
        this.fromX = fromX;
        this.fromY = fromY;
        this.animTicks = 0;
    }

    public boolean updateAnim() {
        if (animTicks < THROW_TICKS) {
            animTicks++;
            if (animTicks == THROW_TICKS) {
                return true;
            }
        }
        return false;
    }

    public boolean isLanded() {
        if (animTicks >= THROW_TICKS) {
            return true;
        }
        return false;
    }

    // 2D çizim metodu
    public void draw(Graphics g) {

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (!isLanded()) {
            double t = animTicks / (double) THROW_TICKS;

            double scale = 0.5 + 0.5 * t;                                       // 0.5 -> 1.0

            int drawW = (int) (width * scale);
            int drawH = (int) (height * scale);
            int cx = (int) (fromX + (x - fromX) * t);
            int cy = (int) (fromY + (y - fromY) * t - Math.sin(Math.PI * t) * 70);

            g2.setColor(type.getColor());
            if (kind.equals("OPERATOR")) {
                g2.fillOval(cx, cy, drawW, drawH);
            } else {
                g2.fillRoundRect(cx, cy, drawW, drawH, 10, 10);
            }

            g2.setColor(Color.DARK_GRAY);
            if (kind.equals("OPERATOR")) {
                g2.drawOval(cx, cy, drawW, drawH);
            } else {
                g2.drawRoundRect(cx, cy, drawW, drawH, 10, 10);
            }
            return;
        }

        if (highlight) {
            g2.setColor(new Color(255, 235, 59, 110));                          // Dış halka (yarı saydam sarı)
            g2.fillRoundRect(x - 6, y - 6, width + 12, height + 12, 16, 16);

            g2.setColor(new Color(255, 215, 0, 210));                           // İç halka (daha belirgin sarı)
            g2.fillRoundRect(x - 3, y - 3, width + 6, height + 6, 12, 12);
        }

        // Katman 2 Gölge 3 piksel sağa, 4 piksel aşağı kaydırılmış yarı saydam siyah
        g2.setColor(new Color(0, 0, 0, 60));
        if (kind.equals("OPERATOR")) {
            int d = Math.min(width, height);                                    // Tam daire için çap
            int ox = x + (width - d) / 2;                                       // Daireyi kutu içinde ortala
            g2.fillOval(ox + 3, y + 4, d, d);
        } else if (kind.equals("LETTER")) {
            g2.fillRect(x + 3, y + 4, width, height);
        } else {
            g2.fillRoundRect(x + 3, y + 4, width, height, 12, 12);
        }

        // Katman 3 Ana şekil türe göre ve ince çerçeve
        g2.setColor(type.getColor());
        g2.setStroke(new BasicStroke(1.5f));

        if (kind.equals("NUMBER")) {
            // Sayılar yuvarlak köşeli kutu
            g2.fillRoundRect(x, y, width, height, 12, 12);
            g2.setColor(Color.DARK_GRAY);
            g2.drawRoundRect(x, y, width, height, 12, 12);
        } else if (kind.equals("OPERATOR")) {
            // İşaretler daire
            int d = Math.min(width, height);
            int ox = x + (width - d) / 2;
            g2.fillOval(ox, y, d, d);
            g2.setColor(Color.DARK_GRAY);
            g2.drawOval(ox, y, d, d);
        } else if (kind.equals("LETTER")) {
            // Harfler kare harf küpü
            g2.fillRect(x, y, width, height);
            g2.setColor(Color.DARK_GRAY);
            g2.drawRect(x, y, width, height);
        } else {
            // Kelimeler dikdörtgen kutu
            g2.fillRoundRect(x, y, width, height, 8, 8);
            g2.setColor(Color.DARK_GRAY);
            g2.drawRoundRect(x, y, width, height, 8, 8);
        }

        // Katman 4 Ortalanmış kalın etiket label
        if (kind.equals("OPERATOR")) {
            g2.setFont(new Font("SansSerif", Font.BOLD, 22));                   // İşaret büyük yazılır
        } else {
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        }
        FontMetrics fm = g2.getFontMetrics();
        int textX = x + (width - fm.stringWidth(label)) / 2;
        int textY = y + (height - fm.getHeight()) / 2 + fm.getAscent();

        // Sarı plastik kutuda siyah, diğer koyu kutularda beyaz yazı daha net okunur
        if (type == TrashType.PLASTIC) {
            g2.setColor(Color.BLACK);
        } else {
            g2.setColor(Color.WHITE);
        }
        g2.drawString(label, textX, textY);

        // Katman 5 Ayar etiketi offset 0 değilse sağ üst köşede "+1" / "-2"
        if (offset != 0) {
            String offsetText = (offset > 0 ? "+" : "") + offset;
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            FontMetrics ofm = g2.getFontMetrics();
            int bw = ofm.stringWidth(offsetText) + 8;
            int bh = 16;
            int bx = x + width - bw / 2 - 4;
            int by = y - 6;

            g2.setColor(new Color(40, 40, 40));
            g2.fillRoundRect(bx, by, bw, bh, 6, 6);
            g2.setColor(Color.YELLOW);
            g2.drawString(offsetText, bx + 4, by + 12);
        }

        // Sonraki çizimleri etkilememesi için çizgi kalınlığını normale döndür
        g2.setStroke(new BasicStroke(1f));
    }
}
