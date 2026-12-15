package view;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class Effects {
    private ArrayList<Particle> particles;
    private Random rnd;
    private int shakeTicks;
    private int badgeTicks;
    private String badgeTitle;

    public Effects() {
        particles = new ArrayList<>();
        rnd = new Random();
        shakeTicks = 0;
        badgeTicks = 0;
        badgeTitle = "";
    }

    public void burst(int x, int y, Color color, int count) {
        for (int i = 0; i < count; i++) {
            double angle = rnd.nextDouble() * Math.PI * 2;
            double speed = 1 + rnd.nextDouble() * 3;
            int life = 25 + rnd.nextInt(16);
            Color c;
            if (i % 2 == 0) {
                c = color;
            } else {
                c = rnd.nextBoolean() ? Color.YELLOW : Color.WHITE;
            }
            particles.add(new Particle(Particle.SPARK, x, y,
                    Math.cos(angle) * speed, Math.sin(angle) * speed, life, c, null));
        }
    }

    public void dust(int x, int y) {
        for (int i = 0; i < 6; i++) {
            double vx = (rnd.nextDouble() - 0.5) * 2;
            double vy = -rnd.nextDouble() * 0.8;
            particles.add(new Particle(Particle.DUST, x, y, vx, vy,
                    20 + rnd.nextInt(10), Color.GRAY, null));
        }
    }

    public void confetti(int fieldWidth) {
        Color[] colors = {Color.RED, Color.YELLOW, new Color(60, 180, 75),
                          new Color(65, 130, 235), Color.ORANGE, new Color(150, 70, 200)};
        for (int i = 0; i < 60; i++) {
            double x = rnd.nextInt(Math.max(1, fieldWidth));
            double y = -10 - rnd.nextInt(60);
            double vx = (rnd.nextDouble() - 0.5) * 2;
            double vy = 1 + rnd.nextDouble() * 2;
            particles.add(new Particle(Particle.CONFETTI, x, y, vx, vy,
                    90 + rnd.nextInt(40), colors[i % colors.length], null));
        }
    }

    public void floatText(int x, int y, String text, Color color) {
        particles.add(new Particle(Particle.TEXT, x, y, 0, 0, 50, color, text));
    }

    public void fly(String label, Color color, int fromX, int fromY, int toX, int toY) {
        Particle p = new Particle(Particle.FLY, fromX, fromY, 0, 0, 60, color, label);
        p.setTarget(toX, toY);
        particles.add(p);
    }

    public void leafFall(int x, int y) {
        particles.add(new Particle(Particle.LEAF, x, y, 0, 1.2, 80, new Color(90, 170, 60), null));
    }

    public void shake() {
        shakeTicks = 12;
    }

    public int getShakeOffset() {
        if (shakeTicks > 0) {
            return (shakeTicks % 2 == 0) ? 4 : -4;
        }
        return 0;
    }

    public void badge(String title) {
        badgeTitle = title;
        badgeTicks = 120;
    }

    public void clear() {
        particles.clear();
        shakeTicks = 0;
        badgeTicks = 0;
    }

    public void update() {
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            if (!p.update()) {
                it.remove();
            }
        }
        if (shakeTicks > 0) {
            shakeTicks--;
        }
        if (badgeTicks > 0) {
            badgeTicks--;
        }
    }

    public void draw(Graphics g, int fieldWidth) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (Particle p : particles) {
            p.draw(g2);
        }

        if (badgeTicks > 0) {
            drawBadge(g2, fieldWidth);
        }
    }

    private void drawBadge(Graphics2D g2, int fieldWidth) {
        int w = 380;
        int h = 90;
        int x = (fieldWidth - w) / 2;
        int elapsed = 120 - badgeTicks;
        int y = Math.min(90, -h + elapsed * 12);

        g2.setColor(new Color(255, 250, 225));
        g2.fillRoundRect(x, y, w, h, 20, 20);
        g2.setStroke(new BasicStroke(4));
        g2.setColor(new Color(240, 190, 20));
        g2.drawRoundRect(x, y, w, h, 20, 20);

        int cx = x + 45;
        int cy = y + h / 2;
        g2.setColor(new Color(255, 150, 0));
        g2.drawArc(cx - 30, cy - 30, 60, 60, badgeTicks * 6, 270);
        g2.setColor(new Color(255, 200, 40));
        g2.fillOval(cx - 18, cy - 18, 36, 36);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2.drawString("★", cx - 11, cy + 9);
        g2.setStroke(new BasicStroke(1));

        g2.setColor(new Color(60, 60, 60));
        g2.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2.drawString("Yeni yetenek: " + badgeTitle, x + 90, y + h / 2 + 9);
    }
}
