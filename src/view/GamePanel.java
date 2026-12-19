package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import javax.swing.JPanel;
import model.GameState;
import model.LevelData;
import model.Player;
import model.PolluterNPC;
import model.TrashItem;

public class GamePanel extends JPanel {

    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;
    public static final int HUD_HEIGHT = 40;
    public static final int CHAIN_BAR_Y = 44;

    private static final String[] SKILL_SYMBOLS = {"+", "−", "×", ":", "H", "K", "Y"};

    private boolean up, down, left, right;
    private boolean confirmPressed, escapePressed, undoPressed;
    private int adjustDelta, operatorKey;

    private GameState state = GameState.MISSION_BRIEFING;
    private LevelData level;
    private Player player;
    private PolluterNPC polluter;
    private ArrayList<TrashItem> visibleTrash = new ArrayList<>();
    private String playerName = "";
    private String statusMessage = "";

    private SortingAnimator sorting;
    private int sortP, sortG, sortPa, sortO;

    private int remainingSeconds, mistakes, runScore, bestScore, streak;
    private int lives = 3;
    private String chainText = "";
    private String skills = "0000000";

    private int stars, leftoverCount, stateTicks;
    private boolean showWarning;

    private int leftP, leftG, leftPa, leftO;
    private ArrayList<String> facts = new ArrayList<>();

    private boolean tourComplete, newRecord;
    private int endScore, endPark;

    private Effects effects;
    private SceneRenderer scene;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(140, 205, 110));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int k = e.getKeyCode();
                setDirection(k, true);
                if (k == KeyEvent.VK_Q) {
                    adjustDelta = -1;
                } else if (k == KeyEvent.VK_E) {
                    adjustDelta = 1;
                } else if (k == KeyEvent.VK_BACK_SPACE) {
                    undoPressed = true;
                } else if (k == KeyEvent.VK_1 || k == KeyEvent.VK_NUMPAD1) {
                    operatorKey = 1;
                } else if (k == KeyEvent.VK_2 || k == KeyEvent.VK_NUMPAD2) {
                    operatorKey = 2;
                } else if (k == KeyEvent.VK_3 || k == KeyEvent.VK_NUMPAD3) {
                    operatorKey = 3;
                } else if (k == KeyEvent.VK_4 || k == KeyEvent.VK_NUMPAD4) {
                    operatorKey = 4;
                } else if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) {
                    confirmPressed = true;
                } else if (k == KeyEvent.VK_ESCAPE) {
                    escapePressed = true;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                setDirection(e.getKeyCode(), false);
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                up = false;
                down = false;
                left = false;
                right = false;
            }
        });
    }

    private void setDirection(int k, boolean pressed) {
        if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) {
            up = pressed;
        } else if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) {
            down = pressed;
        } else if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) {
            left = pressed;
        } else if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) {
            right = pressed;
        }
    }

    public void setRenderData(GameState state, LevelData level, Player player, PolluterNPC polluter,
                              ArrayList<TrashItem> visibleTrash, String playerName) {
        this.state = state;
        this.level = level;
        this.player = player;
        this.polluter = polluter;
        this.visibleTrash = (visibleTrash == null) ? new ArrayList<>() : visibleTrash;
        this.playerName = (playerName == null) ? "" : playerName;
    }

    public void setStatusMessage(String message) {
        statusMessage = (message == null) ? "" : message;
    }

    public void setSortingData(SortingAnimator a, int p, int g, int pa, int o) {
        sorting = a;
        sortP = p;
        sortG = g;
        sortPa = pa;
        sortO = o;
    }

    public boolean isUp() { return up; }
    public boolean isDown() { return down; }
    public boolean isLeft() { return left; }
    public boolean isRight() { return right; }

    public void clearInputFlags() {
        up = false;
        down = false;
        left = false;
        right = false;
        confirmPressed = false;
        escapePressed = false;
        undoPressed = false;
        adjustDelta = 0;
        operatorKey = 0;
    }

    public boolean consumeConfirm() {
        boolean v = confirmPressed;
        confirmPressed = false;
        return v;
    }

    public boolean consumeEscape() {
        boolean v = escapePressed;
        escapePressed = false;
        return v;
    }

    public boolean consumeUndo() {
        boolean v = undoPressed;
        undoPressed = false;
        return v;
    }

    public int consumeAdjust() {
        int v = adjustDelta;
        adjustDelta = 0;
        return v;
    }

    public int consumeOperatorKey() {
        int v = operatorKey;
        operatorKey = 0;
        return v;
    }

    public void setHudData(int remainingSeconds, int mistakes, int runScore, int bestScore, int lives, int streak) {
        this.remainingSeconds = remainingSeconds;
        this.mistakes = mistakes;
        this.runScore = runScore;
        this.bestScore = bestScore;
        this.lives = lives;
        this.streak = streak;
    }

    public void setChainData(String chainText, String skills) {
        this.chainText = (chainText == null) ? "" : chainText;
        this.skills = (skills == null) ? "0000000" : skills;
    }

    public void setResultData(int stars, boolean showWarning, int leftoverCount, int stateTicks) {
        this.stars = stars;
        this.showWarning = showWarning;
        this.leftoverCount = leftoverCount;
        this.stateTicks = stateTicks;
    }

    public void setLeftoverData(int p, int g, int pa, int o, ArrayList<String> facts) {
        leftP = p;
        leftG = g;
        leftPa = pa;
        leftO = o;
        this.facts = (facts == null) ? new ArrayList<>() : facts;
    }

    public void setRunEndData(boolean tourComplete, int score, int park, boolean newRecord) {
        this.tourComplete = tourComplete;
        this.endScore = score;
        this.endPark = park;
        this.newRecord = newRecord;
    }

    public void setEffects(Effects effects) {
        this.effects = effects;
    }

    public void setScene(SceneRenderer scene) {
        this.scene = scene;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (scene != null) {
            scene.drawGround(g2, WIDTH, HEIGHT);
        }

        if (state == GameState.SORTING_END) {
            g2.setColor(new Color(0, 0, 0, 110));
            g2.fillRect(0, 0, WIDTH, HEIGHT);
            if (sorting != null) {
                sorting.draw(g2, WIDTH, HEIGHT, sortP, sortG, sortPa, sortO);
            }
        } else if (state != GameState.RUN_END) {
            for (TrashItem t : visibleTrash) {
                t.draw(g2);
            }
            if (polluter != null && state == GameState.POLLUTER_SCENE && !polluter.isFinished()) {
                polluter.draw(g2);
                drawSpeech(g2, "Kimse görmez, atıvereyim!", polluter.getX(), polluter.getY() - 70);
            }
            if (player != null) {
                player.draw(g2);
            }
        }

        if (scene != null) {
            scene.drawWeather(g2, WIDTH, HEIGHT);
        }
        boolean effectsOnTop = state == GameState.LEVEL_RESULT;
        if (effects != null && !effectsOnTop) {
            effects.draw(g2, WIDTH);
        }

        g2.setStroke(new BasicStroke(1));
        drawHud(g2);

        if (state == GameState.POLLUTER_SCENE || state == GameState.PLAYING || state == GameState.LEVEL_RESULT) {
            drawChainBar(g2);
        }
        if ((state == GameState.PLAYING || state == GameState.CLEANUP) && !statusMessage.isEmpty()) {
            drawStatus(g2);
        }

        if (state == GameState.MISSION_BRIEFING) {
            drawMissionCard(g2);
        } else if (state == GameState.POLLUTER_SCENE) {
            drawPolluterHint(g2);
        } else if (state == GameState.LEVEL_RESULT) {
            if (showWarning) {
                drawWarningCard(g2);
            } else {
                drawStarCard(g2);
            }
        } else if (state == GameState.CLEANUP) {
            drawBanner(g2, "Temizlik zamanı! Kalan atıkları topla · Enter: bitir", new Color(40, 140, 70));
        } else if (state == GameState.SORTING_END) {
            drawSortingSummary(g2);
        } else if (state == GameState.RUN_END) {
            drawRunEndCard(g2);
        }

        if (effects != null && effectsOnTop) {
            effects.draw(g2, WIDTH);
        }
    }

    private void drawHud(Graphics2D g2) {
        g2.setColor(new Color(20, 40, 30, 200));
        g2.fillRect(0, 0, WIDTH, HUD_HEIGHT);

        int park = (level == null) ? 0 : level.getParkNumber();
        int tier = (level == null) ? 0 : level.getTier();
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("Park " + park + " / 15 · Kademe " + tier, 10, 17);

        if (scene != null) {
            g2.setColor(new Color(200, 230, 200));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString(scene.getSeasonName() + " · " + scene.getPlaceName(), 10, 34);
        }

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString("Puan: " + runScore, 205, 17);
        g2.setColor(new Color(255, 215, 90));
        g2.drawString("Rekor: " + bestScore, 205, 34);

        if (remainingSeconds <= 10) {
            g2.setColor(new Color(255, 80, 70));
            g2.setFont(new Font("SansSerif", Font.BOLD, 26));
            g2.drawString("" + Math.max(0, remainingSeconds), 335, 31);
        } else {
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 20));
            g2.drawString("" + remainingSeconds, 335, 28);
        }
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(new Color(200, 230, 200));
        g2.drawString("sn", 375, 28);

        for (int i = 0; i < 3; i++) {
            drawLeaf(g2, 420 + i * 24, 9, i < lives);
        }

        if (streak >= 2) {
            g2.setColor(new Color(255, 200, 40));
            g2.setFont(new Font("SansSerif", Font.BOLD, 15));
            g2.drawString("Seri ×" + streak, 505, 17);
        }
        g2.setColor(new Color(200, 230, 200));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString(playerName, 505, 34);

        for (int i = 0; i < SKILL_SYMBOLS.length; i++) {
            int bx = 618 + i * 25;
            boolean has = i < skills.length() && skills.charAt(i) == '1';
            if (has) {
                g2.setColor(new Color(255, 200, 40));
                g2.fillOval(bx, 9, 22, 22);
                g2.setColor(new Color(120, 80, 0));
            } else {
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fillOval(bx, 9, 22, 22);
                g2.setColor(new Color(160, 170, 160));
            }
            g2.drawOval(bx, 9, 22, 22);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(SKILL_SYMBOLS[i], bx + 11 - fm.stringWidth(SKILL_SYMBOLS[i]) / 2, 25);
        }
    }

    private void drawLeaf(Graphics2D g2, int x, int y, boolean alive) {
        if (alive) {
            g2.setColor(new Color(90, 190, 70));
            g2.fillOval(x, y, 15, 22);
            g2.setColor(new Color(40, 110, 30));
            g2.drawOval(x, y, 15, 22);
            g2.drawLine(x + 7, y + 3, x + 7, y + 21);
        } else {
            g2.setColor(new Color(255, 255, 255, 60));
            g2.drawOval(x, y, 15, 22);
        }
    }

    private void drawChainBar(Graphics2D g2) {
        int shake = (effects == null) ? 0 : effects.getShakeOffset();
        int x = 10 + shake;
        int y = CHAIN_BAR_Y;
        int w = WIDTH - 20;
        int h = 40;

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(x, y, w, h, 20, 20);
        g2.setStroke(new BasicStroke(3));
        g2.setColor(shake != 0 ? new Color(230, 50, 40) : new Color(150, 160, 150));
        g2.drawRoundRect(x, y, w, h, 20, 20);
        g2.setStroke(new BasicStroke(1));

        String target = targetText();
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(target) + 20;
        g2.setColor(new Color(50, 150, 75));
        g2.fillRoundRect(x + 6, y + 6, tw, h - 12, 14, 14);
        g2.setColor(Color.WHITE);
        g2.drawString(target, x + 16, y + 27);

        g2.setColor(new Color(50, 50, 60));
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.drawString(chainText, x + tw + 22, y + 28);
    }

    private String targetText() {
        if (level == null) {
            return "Hedef";
        }
        String mode = level.getMode();
        if ("MATH".equals(mode)) {
            return "Hedef: " + level.getTargetValue();
        }
        if ("PICK".equals(mode)) {
            return "Topla: " + level.getTargetCount() + " kelime";
        }
        if ("Harf".equals(level.getCategory())) {
            return level.getMissionTitle();
        }
        return "Kelime: " + level.getTargetWord();
    }

    private void drawStatus(Graphics2D g2) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(statusMessage) + 40;
        int x = (WIDTH - w) / 2;
        int y = CHAIN_BAR_Y + 50;
        g2.setColor(new Color(255, 240, 150));
        g2.fillRoundRect(x, y, w, 38, 20, 20);
        g2.fillPolygon(new int[]{WIDTH / 2 - 10, WIDTH / 2 + 10, WIDTH / 2}, new int[]{y + 1, y + 1, y - 9}, 3);
        g2.setColor(new Color(200, 150, 20));
        g2.drawRoundRect(x, y, w, 38, 20, 20);
        g2.setColor(new Color(90, 60, 0));
        g2.drawString(statusMessage, x + 20, y + 26);
    }

    private void drawSpeech(Graphics2D g2, String text, int x, int y) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(text) + 20;
        int bx = Math.max(5, Math.min(WIDTH - w - 5, x - w / 2));
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(bx, y, w, 30, 16, 16);
        g2.fillPolygon(new int[]{x - 6, x + 6, x}, new int[]{y + 29, y + 29, y + 40}, 3);
        g2.setColor(new Color(110, 60, 150));
        g2.drawRoundRect(bx, y, w, 30, 16, 16);
        g2.drawString(text, bx + 10, y + 20);
    }

    private void drawBanner(Graphics2D g2, String text, Color color) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(text) + 40;
        int x = (WIDTH - w) / 2;
        int y = HEIGHT - 60;
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 220));
        g2.fillRoundRect(x, y, w, 40, 20, 20);
        g2.setColor(Color.WHITE);
        g2.drawString(text, x + 20, y + 27);
    }

    private void drawPolluterHint(Graphics2D g2) {
        if (polluter == null || !polluter.isFinished()) {
            return;
        }
        for (TrashItem t : visibleTrash) {
            if (!t.isLanded()) {
                return;
            }
        }
        drawBanner(g2, "Kirletici kaçtı! Temizlemek için Enter'a bas", new Color(150, 70, 160));
    }

    private void drawCardBack(Graphics2D g2, int x, int y, int w, int h, Color border) {
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRect(0, 0, WIDTH, HEIGHT);
        g2.setColor(new Color(255, 252, 240));
        g2.fillRoundRect(x, y, w, h, 30, 30);
        g2.setStroke(new BasicStroke(5));
        g2.setColor(border);
        g2.drawRoundRect(x, y, w, h, 30, 30);
        g2.setStroke(new BasicStroke(1));
    }

    private void centerText(Graphics2D g2, String text, int y, Font font, Color color) {
        g2.setFont(font);
        g2.setColor(color);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, (WIDTH - fm.stringWidth(text)) / 2, y);
    }

    private int wrapText(Graphics2D g2, String text, int y, int maxWidth, Font font, Color color) {
        if (text == null || text.isEmpty()) {
            return y;
        }
        g2.setFont(font);
        g2.setColor(color);
        FontMetrics fm = g2.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(test) > maxWidth && line.length() > 0) {
                g2.drawString(line.toString(), (WIDTH - fm.stringWidth(line.toString())) / 2, y);
                y += fm.getHeight();
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        g2.drawString(line.toString(), (WIDTH - fm.stringWidth(line.toString())) / 2, y);
        return y + fm.getHeight();
    }

    private void drawMissionCard(Graphics2D g2) {
        drawCardBack(g2, 90, 80, 620, 440, new Color(60, 160, 80));
        int park = (level == null) ? 0 : level.getParkNumber();
        int tier = (level == null) ? 0 : level.getTier();
        centerText(g2, "Park " + park + " · Kademe " + tier, 125, new Font("SansSerif", Font.BOLD, 24), new Color(50, 130, 70));
        if (scene != null) {
            centerText(g2, scene.getSeasonName() + " · " + scene.getPlaceName(), 160, new Font("SansSerif", Font.PLAIN, 24), new Color(90, 90, 90));
        }
        int y = 215;
        if (level != null) {
            y = wrapText(g2, level.getMissionTitle(), y, 560, new Font("SansSerif", Font.BOLD, 30), new Color(40, 40, 50));
            y = wrapText(g2, level.getMissionDescription(), y + 5, 560, new Font("SansSerif", Font.PLAIN, 24), new Color(60, 60, 70));
        }
        if (scene != null) {
            wrapText(g2, scene.getSceneFact(), y + 15, 540, new Font("SansSerif", Font.ITALIC, 24), new Color(40, 120, 60));
        }
        centerText(g2, "Başlamak için Enter'a bas", 495, new Font("SansSerif", Font.BOLD, 24), new Color(200, 100, 30));
    }

    private void drawStarCard(Graphics2D g2) {
        drawCardBack(g2, 140, 195, 520, 330, new Color(240, 190, 20));
        centerText(g2, "Görev tamam!", 250, new Font("SansSerif", Font.BOLD, 36), new Color(50, 130, 70));

        int cy = 340;
        for (int i = 0; i < 3; i++) {
            int cx = WIDTH / 2 + (i - 1) * 120;
            drawStar(g2, cx, cy, 44, new Color(220, 220, 220), false);
            int appear = (i + 1) * 15;
            if (i < stars && stateTicks >= appear) {
                double scale = Math.min(1.0, (stateTicks - appear + 1) / 10.0);
                double pop = scale < 1.0 ? scale * 1.2 : 1.0;
                drawStar(g2, cx, cy, (int) (44 * pop), new Color(255, 200, 30), true);
            }
        }

        centerText(g2, "Bitirdin · Az hata · Hızlı", 425, new Font("SansSerif", Font.PLAIN, 20), new Color(110, 110, 110));
        if (stateTicks >= (stars + 1) * 15) {
            centerText(g2, "Devam etmek için Enter", 490, new Font("SansSerif", Font.BOLD, 24), new Color(200, 100, 30));
        }
    }

    private void drawStar(Graphics2D g2, int cx, int cy, int r, Color color, boolean filled) {
        int[] xs = new int[10];
        int[] ys = new int[10];
        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            double rr = (i % 2 == 0) ? r : r * 0.45;
            xs[i] = (int) (cx + Math.cos(angle) * rr);
            ys[i] = (int) (cy + Math.sin(angle) * rr);
        }
        g2.setColor(color);
        if (filled) {
            g2.fillPolygon(xs, ys, 10);
            g2.setColor(new Color(200, 140, 0));
            g2.setStroke(new BasicStroke(2));
            g2.drawPolygon(xs, ys, 10);
            g2.setStroke(new BasicStroke(1));
        } else {
            g2.setStroke(new BasicStroke(3));
            g2.drawPolygon(xs, ys, 10);
            g2.setStroke(new BasicStroke(1));
        }
    }

    private void drawWarningCard(Graphics2D g2) {
        if (leftoverCount > 0) {
            drawCardBack(g2, 120, 150, 560, 290, new Color(230, 130, 30));
            centerText(g2, "Dur, park hâlâ kirli!", 210, new Font("SansSerif", Font.BOLD, 34), new Color(210, 100, 20));
            centerText(g2, "Yerde " + leftoverCount + " atık kaldı.", 270, new Font("SansSerif", Font.PLAIN, 26), new Color(60, 60, 70));
            centerText(g2, "Kalan sürede topla, her biri +5 puan!", 315, new Font("SansSerif", Font.PLAIN, 24), new Color(60, 60, 70));
        } else {
            drawCardBack(g2, 120, 150, 560, 290, new Color(60, 160, 80));
            centerText(g2, "Park tertemiz!", 225, new Font("SansSerif", Font.BOLD, 36), new Color(50, 130, 70));
            centerText(g2, "Yerde hiç atık kalmadı.", 290, new Font("SansSerif", Font.PLAIN, 26), new Color(60, 60, 70));
        }
        centerText(g2, "Devam etmek için Enter", 405, new Font("SansSerif", Font.BOLD, 24), new Color(200, 100, 30));
    }

    private void drawSortingSummary(Graphics2D g2) {
        boolean done = sorting == null || sorting.isFinished();
        g2.setColor(new Color(255, 252, 240, 235));
        g2.fillRoundRect(50, 52, 700, 230, 26, 26);
        g2.setStroke(new BasicStroke(3));
        g2.setColor(new Color(60, 160, 80));
        g2.drawRoundRect(50, 52, 700, 230, 26, 26);
        g2.setStroke(new BasicStroke(1));

        centerText(g2, done ? "Ayrıştırma bitti!" : "Atıklar kutulara gidiyor...", 90,
                new Font("SansSerif", Font.BOLD, 26), new Color(50, 130, 70));

        int left = leftP + leftG + leftPa + leftO;
        int y = 125;
        if (left == 0) {
            centerText(g2, "Parkta hiç atık kalmadı, süpersin!", y, new Font("SansSerif", Font.PLAIN, 22), new Color(60, 60, 70));
        } else {
            centerText(g2, "Parkta kalan: Plastik " + leftP + " · Cam " + leftG + " · Kağıt " + leftPa + " · Organik " + leftO,
                    y, new Font("SansSerif", Font.BOLD, 19), new Color(200, 90, 20));
            y += 30;
            int shown = 0;
            for (String fact : facts) {
                if (shown == 3) {
                    break;
                }
                centerText(g2, fact, y, new Font("SansSerif", Font.PLAIN, 18), new Color(70, 70, 80));
                y += 26;
                shown++;
            }
        }
        if (done) {
            centerText(g2, "Devam etmek için Enter", 266, new Font("SansSerif", Font.BOLD, 22), new Color(200, 100, 30));
        }
    }

    private void drawRunEndCard(Graphics2D g2) {
        drawCardBack(g2, 120, 110, 560, 380, tourComplete ? new Color(240, 190, 20) : new Color(60, 160, 80));
        String title = tourComplete ? "Turu tamamladın!" : "Harika! " + Math.max(0, endPark - 1) + " park temizledin!";
        centerText(g2, title, 180, new Font("SansSerif", Font.BOLD, 34), new Color(50, 130, 70));
        centerText(g2, "Puan: " + endScore, 250, new Font("SansSerif", Font.BOLD, 32), new Color(40, 40, 50));
        centerText(g2, "Ulaşılan park: " + endPark + " / 15", 300, new Font("SansSerif", Font.PLAIN, 26), new Color(80, 80, 90));
        if (newRecord) {
            int size = 30 + (int) (Math.abs(Math.sin(stateTicks * 0.1)) * 6);
            centerText(g2, "Yeni rekor!", 370, new Font("SansSerif", Font.BOLD, size), new Color(230, 160, 0));
        }
        centerText(g2, "Skor tablosu için Enter", 455, new Font("SansSerif", Font.BOLD, 24), new Color(200, 100, 30));
    }
}
