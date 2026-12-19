package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import model.TrashItem;
import model.TrashType;

public class SortingAnimator {

    private ArrayList<TrashItem> collectedItems;
    private int currentIndex;
    private double progress;
    private boolean finished;
    private TrashType lastSortedType;

    public SortingAnimator() {
        collectedItems = new ArrayList<>();
        currentIndex = 0;
        progress = 0;
        finished = true;
        lastSortedType = null;
    }

    public void start(ArrayList<TrashItem> collected) {
        collectedItems = new ArrayList<>();
        if (collected != null) {
            collectedItems.addAll(collected);
        }
        currentIndex = 0;
        progress = 0;
        lastSortedType = null;
        finished = collectedItems.isEmpty();
    }

    public boolean update() {
        if (finished) {
            if (progress < 1.0) {
                progress += 0.05;
            }
            return false;
        }
        progress += 0.05;
        if (progress >= 1.0) {
            lastSortedType = collectedItems.get(currentIndex).getType();
            currentIndex++;
            progress = 0;
            if (currentIndex >= collectedItems.size()) {
                finished = true;
            }
            return true;
        }
        return false;
    }

    public TrashType getLastSortedType() {
        return lastSortedType;
    }

    public boolean isFinished() {
        return finished;
    }

    public int getBinCenterX(TrashType type, int fieldWidth) {
        int slot = fieldWidth / 4;
        return slot * type.ordinal() + slot / 2;
    }

    public int getBinTopY(int fieldHeight) {
        return fieldHeight - 190;
    }

    public void draw(Graphics g, int fieldWidth, int fieldHeight, int pCount, int gCount, int paCount, int oCount) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int[] counts = {pCount, gCount, paCount, oCount};
        TrashItem moving = null;
        if (!finished && currentIndex < collectedItems.size()) {
            moving = collectedItems.get(currentIndex);
        }

        int top = getBinTopY(fieldHeight);
        for (TrashType t : TrashType.values()) {
            int cx = getBinCenterX(t, fieldWidth);
            boolean open = moving != null && moving.getType() == t && progress > 0.55;
            boolean bump = t == lastSortedType && progress < 0.3;
            drawBin(g2, t, cx, top, open, counts[t.ordinal()], bump);
        }

        int pileX = fieldWidth / 2;
        int pileY = top - 100;
        int waiting = collectedItems.size() - currentIndex - (moving != null ? 1 : 0);
        int shown = Math.min(5, waiting);
        for (int i = 0; i < shown; i++) {
            TrashItem it = collectedItems.get(collectedItems.size() - 1 - i);
            int ox = (i % 3 - 1) * 26;
            int oy = -(i / 3) * 14 + (i % 2) * 4;
            drawItemBox(g2, it.getLabel(), it.getType().getColor(), pileX + ox, pileY + oy, 0.8);
        }
        if (waiting > shown) {
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            g2.drawString("+" + (waiting - shown), pileX + 50, pileY + 6);
        }

        if (moving != null) {
            int tx = getBinCenterX(moving.getType(), fieldWidth);
            int ty = top - 10;
            double t = Math.min(1.0, progress);
            double x = pileX + (tx - pileX) * t;
            double y = pileY + (ty - pileY) * t - Math.sin(Math.PI * t) * 50;
            drawItemBox(g2, moving.getLabel(), moving.getType().getColor(), (int) x, (int) y, 1.0 - 0.4 * t);
        }
    }

    private void drawBin(Graphics2D g2, TrashType type, int cx, int top, boolean open, int count, boolean bump) {
        Color body = type.getColor();
        Color dark = body.darker();

        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillOval(cx - 50, top + 122, 100, 16);

        int[] xs = {cx - 48, cx + 48, cx + 42, cx - 42};
        int[] ys = {top, top, top + 120, top + 120};
        g2.setColor(body);
        g2.fillPolygon(xs, ys, 4);
        g2.setStroke(new BasicStroke(2));
        g2.setColor(dark);
        g2.drawPolygon(xs, ys, 4);
        for (int i = -1; i <= 1; i++) {
            g2.drawLine(cx + i * 26, top + 60, cx + i * 24, top + 108);
        }

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        FontMetrics fm = g2.getFontMetrics();
        String name = type.getDisplayName();
        g2.drawString(name, cx - fm.stringWidth(name) / 2, top + 30);

        int[] tx = {cx, cx + 13, cx - 13};
        int[] ty = {top + 40, top + 62, top + 62};
        g2.drawPolygon(tx, ty, 3);
        g2.fillPolygon(new int[]{cx + 3, cx + 9, cx + 1}, new int[]{top + 45, top + 49, top + 51}, 3);
        g2.fillPolygon(new int[]{cx + 4, cx - 2, cx + 6}, new int[]{top + 59, top + 62, top + 66}, 3);
        g2.fillPolygon(new int[]{cx - 10, cx - 5, cx - 12}, new int[]{top + 54, top + 50, top + 48}, 3);

        g2.setColor(new Color(40, 40, 40));
        g2.fillOval(cx - 40, top + 112, 18, 18);
        g2.fillOval(cx + 22, top + 112, 18, 18);
        g2.setColor(Color.GRAY);
        g2.fillOval(cx - 35, top + 117, 8, 8);
        g2.fillOval(cx + 27, top + 117, 8, 8);

        AffineTransform old = g2.getTransform();
        if (open) {
            g2.rotate(-0.6, cx + 52, top - 2);
        }
        g2.setColor(dark);
        g2.fillRoundRect(cx - 54, top - 14, 108, 16, 8, 8);
        g2.setColor(dark.darker());
        g2.fillRoundRect(cx - 62, top - 10, 12, 8, 4, 4);
        g2.setTransform(old);

        double scale = bump ? 1.4 : 1.0;
        int r = (int) (17 * scale);
        int by = top - 44;
        g2.setColor(Color.WHITE);
        g2.fillOval(cx - r, by - r, r * 2, r * 2);
        g2.setColor(dark);
        g2.drawOval(cx - r, by - r, r * 2, r * 2);
        g2.setFont(new Font("SansSerif", Font.BOLD, (int) (18 * scale)));
        fm = g2.getFontMetrics();
        String c = "" + count;
        g2.drawString(c, cx - fm.stringWidth(c) / 2, by + fm.getAscent() / 2 - 2);
        g2.setStroke(new BasicStroke(1));
    }

    private void drawItemBox(Graphics2D g2, String label, Color color, int x, int y, double scale) {
        g2.setFont(new Font("SansSerif", Font.BOLD, (int) Math.max(9, 16 * scale)));
        FontMetrics fm = g2.getFontMetrics();
        String text = label == null ? "" : label;
        int w = Math.max((int) (30 * scale), fm.stringWidth(text) + (int) (14 * scale));
        int h = (int) (28 * scale);
        g2.setColor(color);
        g2.fillRoundRect(x - w / 2, y - h / 2, w, h, 8, 8);
        g2.setColor(color.darker());
        g2.drawRoundRect(x - w / 2, y - h / 2, w, h, 8, 8);
        g2.setColor(Color.WHITE);
        g2.drawString(text, x - fm.stringWidth(text) / 2, y + fm.getAscent() / 2 - 2);
    }
}
