package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

public class Particle {
    public static final int SPARK = 0;
    public static final int DUST = 1;
    public static final int CONFETTI = 2;
    public static final int TEXT = 3;
    public static final int FLY = 4;
    public static final int LEAF = 5;
    public static final int SNOW = 6;
    public static final int PETAL = 7;
    public static final int RAIN = 8;
    public static final int FIREFLY = 9;
    public static final int SMOKE = 10;
    public static final int RIPPLE = 11;
    public static final int BUTTERFLY = 12;
    public static final int FIREWORK = 13;

    private double x, y, vx, vy;
    private int life, maxLife, kind;
    private Color color;
    private String text;
    private int toX, toY;

    public Particle(int kind, double x, double y, double vx, double vy,
                    int life, Color color, String text) {
        this.kind = kind;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = Math.max(1, life);
        this.color = (color == null) ? Color.WHITE : color;
        this.text = text;
        this.toX = (int) x;
        this.toY = (int) y;
    }

    public void setTarget(int toX, int toY) {
        this.toX = toX;
        this.toY = toY;
    }

    public boolean update() {
        x += vx;
        y += vy;
        life--;

        switch (kind) {
            case SPARK:
            case CONFETTI:
                vy += 0.25;
                break;
            case DUST:
                vx *= 0.9;
                vy *= 0.9;
                break;
            case TEXT:
                y -= 0.8;
                break;
            case LEAF:
                x += Math.sin(life * 0.2) * 1.5;
                break;
            case FLY:
                x += (toX - x) * 0.18;
                y += (toY - y) * 0.18;
                if (Math.abs(toX - x) < 4 && Math.abs(toY - y) < 4) {
                    life = 0;
                }
                break;
            case SNOW:
                x += Math.sin(life * 0.05) * 0.6;
                break;
            case PETAL:
                x += Math.sin(life * 0.1) * 0.8;
                break;
            case FIREFLY:
                vx += (Math.random() - 0.5) * 0.3;
                vy += (Math.random() - 0.5) * 0.3;
                vx = Math.max(-1, Math.min(1, vx));
                vy = Math.max(-1, Math.min(1, vy));
                break;
            case SMOKE:
                vx *= 0.98;
                break;
            case BUTTERFLY:
                y += Math.sin(life * 0.3) * 1.5;
                break;
            case FIREWORK:
                vx *= 0.96;
                vy = vy * 0.96 + 0.05;
                break;
            default:
                break;
        }
        return life > 0;
    }

    public void draw(Graphics g) {
        int ix = (int) x;
        int iy = (int) y;
        int age = maxLife - life;
        int alpha = Math.max(0, Math.min(255, (int) (255.0 * life / maxLife)));
        Color fade = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);

        switch (kind) {
            case SPARK:
            case FIREWORK:
                g.setColor(fade);
                g.drawLine(ix - 3, iy - 3, ix + 3, iy + 3);
                g.drawLine(ix - 3, iy + 3, ix + 3, iy - 3);
                g.fillOval(ix - 1, iy - 1, 3, 3);
                break;
            case CONFETTI: {
                g.setColor(fade);
                int w = (int) (Math.abs(Math.cos(life * 0.3)) * 8) + 1;
                g.fillRect(ix - w / 2, iy - 3, w, 6);
                break;
            }
            case DUST: {
                int size = 6 + age / 2;
                g.setColor(new Color(150, 150, 150, alpha / 2));
                g.fillOval(ix - size / 2, iy - size / 2, size, size);
                break;
            }
            case TEXT: {
                g.setFont(new Font("SansSerif", Font.BOLD, 20));
                FontMetrics fm = g.getFontMetrics();
                int w = fm.stringWidth(text == null ? "" : text);
                g.setColor(new Color(0, 0, 0, alpha / 2));
                g.drawString(text == null ? "" : text, ix - w / 2 + 2, iy + 2);
                g.setColor(fade);
                g.drawString(text == null ? "" : text, ix - w / 2, iy);
                break;
            }
            case FLY: {
                g.setColor(color);
                g.fillRoundRect(ix - 13, iy - 10, 26, 20, 8, 8);
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.BOLD, 12));
                if (text != null) {
                    int w = g.getFontMetrics().stringWidth(text);
                    g.drawString(text, ix - w / 2, iy + 5);
                }
                break;
            }
            case LEAF:
                g.setColor(fade);
                g.fillOval(ix - 7, iy - 4, 14, 8);
                g.setColor(new Color(80, 50, 20, alpha));
                g.drawLine(ix - 7, iy, ix + 7, iy);
                break;
            case SNOW:
                g.setColor(new Color(255, 255, 255, alpha));
                g.fillOval(ix - 3, iy - 3, 6, 6);
                g.setColor(new Color(210, 210, 220, alpha));
                g.drawOval(ix - 3, iy - 3, 6, 6);
                break;
            case PETAL:
                g.setColor(fade);
                g.fillOval(ix - 4, iy - 2, 8, 5);
                break;
            case RAIN:
                g.setColor(new Color(90, 140, 230, Math.max(alpha, 120)));
                g.drawLine(ix, iy, ix + (int) vx * 2, iy + 9);
                break;
            case FIREFLY: {
                int glow = (int) (128 + 127 * Math.sin(life * 0.2));
                g.setColor(new Color(220, 255, 90, glow / 3));
                g.fillOval(ix - 6, iy - 6, 12, 12);
                g.setColor(new Color(220, 255, 90, glow));
                g.fillOval(ix - 2, iy - 2, 4, 4);
                break;
            }
            case SMOKE: {
                int size = 10 + age / 3;
                g.setColor(new Color(130, 130, 130, alpha / 2));
                g.fillOval(ix - size / 2, iy - size / 2, size, size);
                break;
            }
            case RIPPLE: {
                int size = 4 + age;
                g.setColor(fade);
                g.drawOval(ix - size / 2, iy - size / 4, size, size / 2);
                break;
            }
            case BUTTERFLY: {
                int wing = (int) (Math.abs(Math.sin(life * 0.4)) * 8) + 2;
                g.setColor(fade);
                g.fillOval(ix - wing, iy - 4, wing, 8);
                g.fillOval(ix, iy - 4, wing, 8);
                g.setColor(new Color(40, 40, 40, alpha));
                g.drawLine(ix, iy - 4, ix, iy + 4);
                break;
            }
            default:
                break;
        }
    }
}
