package model;

import java.awt.Color;
import java.awt.Graphics;

public class PolluterNPC {

    private int x;
    private int y;
    private int speed;
    private boolean finished;
    private int nextDropIndex;
    private int armTicks;

    public PolluterNPC(int startX, int y, int speed) {
        this.x = startX;
        this.y = y;
        this.speed = speed;
        this.finished = false;
        this.nextDropIndex = 0;
        this.armTicks = 0;
    }

    public void reset(int startX, int y) {
        this.x = startX;
        this.y = y;
        this.finished = false;
        this.nextDropIndex = 0;
        this.armTicks = 0;
    }

    public boolean update(int fieldWidth, int totalTrashCount) {
        if (finished) {
            return false;
        }

        x += speed;

        if (armTicks > 0) {
            armTicks--;
        }

        int dropX = (nextDropIndex + 1) * fieldWidth / (totalTrashCount + 1);

        if (nextDropIndex < totalTrashCount && x >= dropX) {
            nextDropIndex++;
            armTicks = 10;
            return true;
        }

        if (x > fieldWidth) {
            finished = true;
        }

        return false;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isFinished() {
        return finished;
    }

    public void draw(Graphics g) {
        if (finished) {
            return;
        }

        // 1.Gölge en altta 
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(x + 4, y + 45, 24, 8);

        // 2.Bacaklar 
        int step = Math.abs(x / 8) % 2;
        int leftLegX = x + (step == 0 ? 7 : 13);
        int rightLegX = x + (step == 0 ? 19 : 13);

        g.setColor(new Color(45, 45, 60));
        g.fillRect(leftLegX, y + 34, 5, 14);
        g.fillRect(rightLegX, y + 34, 5, 14);

        // 3 Mor gövde
        g.setColor(new Color(125, 60, 175));
        g.fillRect(x + 6, y + 16, 20, 20);

        //4 Kol 
        if (armTicks > 0) {
            g.setColor(new Color(105, 45, 150));
            g.fillRect(x + 22, y + 6, 6, 16);
            g.setColor(new Color(245, 205, 170));
            g.fillOval(x + 22, y + 3, 6, 6);
        } else {
            g.setColor(new Color(105, 45, 150));
            g.fillRect(x + 22, y + 20, 6, 14);
            g.setColor(new Color(245, 205, 170));
            g.fillOval(x + 22, y + 32, 6, 6);
        }

        // 5. Ten rengi baş
        g.setColor(new Color(245, 205, 170));
        g.fillOval(x + 8, y + 2, 16, 16);

        // 6. Göz (sağa bakıyor)
        g.setColor(Color.BLACK);
        g.fillOval(x + 18, y + 8, 3, 3);

        // 7. Şapka (kubbe + siperlik)
        g.setColor(new Color(70, 30, 110));
        g.fillArc(x + 7, y - 3, 18, 14, 0, 180);
        g.fillRect(x + 7, y + 3, 22, 3);
    }
}
