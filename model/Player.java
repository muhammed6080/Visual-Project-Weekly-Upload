package model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Player {

    public static final int WIDTH = 56;
    public static final int HEIGHT = 48;
    public static final int SPEED = 4;

    private int x;
    private int y;
    private boolean facingLeft;
    private int lidTicks;
    private int walkTicks;

    public Player(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.facingLeft = false;
        this.lidTicks = 0;
        this.walkTicks = 0;
    }

    public void resetPosition(int x, int y) {
        this.x = x;
        this.y = y;
        this.facingLeft = false;
        this.lidTicks = 0;
        this.walkTicks = 0;
    }

    public void move(boolean up, boolean down, boolean left, boolean right, int fieldWidth, int fieldHeight, int hudHeight) {
        boolean moved = false;

        if (up) {
            y -= SPEED;
            moved = true;
        }
        if (down) {
            y += SPEED;
            moved = true;
        }
        if (left) {
            x -= SPEED;
            facingLeft = true;
            moved = true;
        }
        if (right) {
            x += SPEED;
            facingLeft = false;
            moved = true;
        }

        if (moved) {
            walkTicks++;
        }

        x = Math.max(0, Math.min(fieldWidth - WIDTH, x));
        y = Math.max(hudHeight, Math.min(fieldHeight - HEIGHT, y));
    }

    public void openLid() {
        lidTicks = 12;
    }

    public void updateAnim() {
        if (lidTicks > 0) {
            lidTicks--;
        }
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getBinX() {
        return facingLeft ? (x + 14) : (x + WIDTH - 14);
    }

    public int getBinY() {
        return y + 14;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int step = (walkTicks / 6) % 2;
        int lidLift = lidTicks / 2;

        int childX = facingLeft ? (x + 30) : (x + 2);
        int binX = facingLeft ? (x + 2) : (x + 30);

        //  1. BÖLÜM: ÇOCUK ÇİZİMİ 
        // Gölge
        g.setColor(new Color(0, 0, 0, 45));
        g.fillOval(childX + 2, y + 42, 20, 6);

        // Bacaklar 
        int leftLegX = childX + (step == 0 ? 5 : 8);
        int rightLegX = childX + (step == 0 ? 14 : 11);
        g.setColor(new Color(45, 60, 85));
        g.fillRect(leftLegX, y + 32, 5, 13);
        g.fillRect(rightLegX, y + 32, 5, 13);

        // Turuncu yelek (gövde)
        g.setColor(new Color(240, 130, 30));
        g.fillRect(childX + 4, y + 16, 16, 17);

        // Ten rengi baş
        g.setColor(new Color(245, 205, 170));
        g.fillOval(childX + 5, y + 3, 14, 14);

        // Göz 
        g.setColor(Color.BLACK);
        int eyeX = facingLeft ? (childX + 7) : (childX + 14);
        g.fillOval(eyeX, y + 8, 3, 3);

        // Yeşil kasket 
        g.setColor(new Color(45, 145, 65));
        g.fillArc(childX + 4, y - 1, 16, 12, 0, 180);
        int brimX = facingLeft ? (childX + 1) : (childX + 11);
        g.fillRect(brimX, y + 4, 12, 3);

        // 2. BÖLÜM: TEKERLEKLİ ÇÖP KUTUSU ÇİZİMİ 
        // Kutu altı gölge
        g.setColor(new Color(0, 0, 0, 45));
        g.fillOval(binX + 2, y + 42, 20, 6);

        // Arka sap 
        int handleBinX = facingLeft ? (binX + 22) : (binX + 2);
        int handleChildX = facingLeft ? (childX + 4) : (childX + 20);
        g2.setColor(new Color(65, 65, 75));
        g2.setStroke(new BasicStroke(3));
        g2.drawLine(handleBinX, y + 18, handleChildX, y + 22);
        g2.setStroke(new BasicStroke(1));

        // Gövde: aşağı doğru daralan yeşil yamuk (4 nokta)
        int[] bx = {binX + 1, binX + 23, binX + 20, binX + 4};
        int[] by = {y + 17, y + 17, y + 41, y + 41};
        g.setColor(new Color(50, 165, 75));
        g.fillPolygon(bx, by, 4);

        // Gövdede 3 dikey koyu yeşil oluk
        g.setColor(new Color(30, 115, 50));
        g.drawLine(binX + 7, y + 20, binX + 7, y + 39);
        g.drawLine(binX + 12, y + 20, binX + 12, y + 39);
        g.drawLine(binX + 17, y + 20, binX + 17, y + 39);

        // Gövde ortasında beyaz geri dönüşüm üçgeni ve köşe ok uçları
        int[] tx = {binX + 12, binX + 17, binX + 7};
        int[] ty = {y + 24, y + 33, y + 33};
        g.setColor(Color.WHITE);
        g.drawPolygon(tx, ty, 3);
        g.drawLine(binX + 12, y + 24, binX + 10, y + 26);
        g.drawLine(binX + 12, y + 24, binX + 14, y + 26);
        g.drawLine(binX + 17, y + 33, binX + 15, y + 31);
        g.drawLine(binX + 17, y + 33, binX + 15, y + 34);
        g.drawLine(binX + 7, y + 33, binX + 9, y + 31);
        g.drawLine(binX + 7, y + 33, binX + 9, y + 34);

        // Hareketli kapak (gövdeden geniş, lidLift kadar yukarı kalkar) + ön tutma çıkıntısı
        int lidY = y + 12 - lidLift;
        g.setColor(new Color(38, 135, 60));
        g.fillRoundRect(binX - 1, lidY, 26, 6, 4, 4);
        int tabX = facingLeft ? (binX - 2) : (binX + 24);
        g.fillRect(tabX, lidY + 2, 2, 3);

        // İki siyah tekerlek ve gri göbekleri
        g.setColor(Color.BLACK);
        g.fillOval(binX + 3, y + 39, 8, 8);
        g.fillOval(binX + 13, y + 39, 8, 8);
        g.setColor(Color.GRAY);
        g.fillOval(binX + 5, y + 41, 4, 4);
        g.fillOval(binX + 15, y + 41, 4, 4);
    }

}
