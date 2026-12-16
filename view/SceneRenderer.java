package view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import model.LevelManager;

public class SceneRenderer {

    // Sabitler ve mevsim renk paletleri
    public static final String[] SEASON_NAMES = {
        "İlkbahar", "Yaz", "Sonbahar", "Kış", "Gece festivali"
    };

    public static final String[] PLACE_NAMES = {
        "Çiçekli park", "Göl kenarı", "Okul bahçesi",
        "Sahil", "Piknik alanı", "Şehir meydanı",
        "Orman yolu", "Rüzgârlı park", "Meyve bahçesi",
        "Karlı park", "Donmuş göl", "Köy yolu",
        "Fenerli park", "Yıldızlı kamp", "Festival meydanı"
    };

    public static final int MAX_WEATHER = 80;
    public static final int MAX_FOOTPRINTS = 25;

    private static final Color[] GROUND_COLORS = {
        new Color(145, 215, 130), // İlkbahar: açık yeşil
        new Color(235, 215, 150), // Yaz: kum / sıcak zemin
        new Color(195, 185, 100), // Sonbahar: sarımsı çimen
        new Color(235, 244, 252), // Kış: beyaz kar
        new Color(25, 55, 40)     // Gece festivali: koyu yeşil
    };

    private static final Color[] ROAD_COLORS = {
        new Color(210, 190, 155), // İlkbahar
        new Color(220, 195, 135), // Yaz
        new Color(175, 145, 105), // Sonbahar
        new Color(205, 220, 235), // Kış
        new Color(75, 80, 90)     // Gece festivali: gri yol
    };

    private static final Color[] TREE_COLORS = {
        new Color(245, 155, 185), // İlkbahar: pembe çiçekli
        new Color(65, 160, 75),   // Yaz: canlı yeşil
        new Color(215, 95, 40),   // Sonbahar: turuncu-kırmızı
        new Color(35, 95, 65),    // Kış: koyu yeşil (üstü karlı)
        new Color(20, 75, 45)     // Gece festivali: koyu yaprak
    };

    private int parkNumber;
    private int season;
    private int place;
    private int ticks;
    private int celebrateTicks;
    private Random rnd;
    private ArrayList<Particle> weather;
    private ArrayList<Point> footprints;
    private ArrayList<Point> fallenLeaves;

    public SceneRenderer() {
        this.rnd = new Random();
        this.weather = new ArrayList<>();
        this.footprints = new ArrayList<>();
        this.fallenLeaves = new ArrayList<>();
        this.parkNumber = 1;
        this.season = 0;
        this.place = 0;
        this.ticks = 0;
        this.celebrateTicks = 0;
    }

    public void setPark(int parkNumber) {
        this.parkNumber = Math.max(1, Math.min(15, parkNumber));
        this.season = (this.parkNumber - 1) / 3;
        this.place = (this.parkNumber - 1) % 3;
        this.weather.clear();
        this.footprints.clear();
        this.fallenLeaves.clear();
        this.ticks = 0;
        this.celebrateTicks = 0;
    }

    public String getSeasonName() {
        return SEASON_NAMES[season];
    }

    public String getPlaceName() {
        return PLACE_NAMES[parkNumber - 1];
    }

    public String getSceneFact() {
        switch (season) {
            case 0:
                return "Çiçekler temiz toprakta açar; çöpler toprağı kirletir.";
            case 1:
                return "Denize atılan plastik, balıklara ve kaplumbağalara zarar verir.";
            case 2:
                return "Düşen yapraklar kompost olup toprağı besler.";
            case 3:
                return "Karın altında kalan çöpler bahar gelince yeniden ortaya çıkar.";
            case 4:
                return "Temiz bir park gece de güzeldir; çöpünü kutuya at!";
            default:
                return "";
        }
    }

    public void update(int playerX, int playerY, boolean playerMoving) {
        ticks++;

        // Tur sonu 3 saniyelik havai fişek gösterisi
        if (celebrateTicks > 0) {
            celebrateTicks--;
            if (celebrateTicks % 25 == 0) {
                int fx = 140 + rnd.nextInt(520);
                int fy = 100 + rnd.nextInt(150);
                spawnFireworkBurst(fx, fy);
            }
        }

        if (weather.size() < MAX_WEATHER) {
            if (season == 0) {
                // İlkbahar
                if (place == 0 || place == 1) {
                    if (ticks % 10 == 0) {
                        double px = rnd.nextInt(800);
                        weather.add(new Particle(
                                Particle.PETAL, px, 40,
                                0.6 + rnd.nextDouble() * 0.8, 0.8 + rnd.nextDouble() * 0.8,
                                220, new Color(255, 175, 200), ""
                        ));
                    }
                    if (place == 0 && ticks % 45 == 0 && weather.size() < MAX_WEATHER) {
                        Color[] bColors = {Color.YELLOW, Color.ORANGE, new Color(180, 110, 255)};
                        weather.add(new Particle(
                                Particle.BUTTERFLY, 40 + rnd.nextInt(720), 100 + rnd.nextInt(380),
                                (rnd.nextBoolean() ? 1 : -1) * (1.0 + rnd.nextDouble()), 0.2,
                                180, bColors[rnd.nextInt(bColors.length)], ""
                        ));
                    }
                    if (place == 1 && ticks % 30 == 0 && weather.size() < MAX_WEATHER) {
                        weather.add(new Particle(
                                Particle.RIPPLE, 550 + rnd.nextInt(200), 105 + rnd.nextInt(100),
                                0, 0, 50, new Color(210, 240, 255), ""
                        ));
                    }
                } else {
                    // Park 3: Okul bahçesi (su birikintisi halkası önce, yağmur için 5 parçacık pay)
                    if (ticks % 20 == 0 && weather.size() < MAX_WEATHER) {
                        weather.add(new Particle(
                                Particle.RIPPLE, 120 + rnd.nextInt(140), 430 + rnd.nextInt(70),
                                0, 0, 40, new Color(160, 205, 250), ""
                        ));
                    }
                    if (weather.size() < MAX_WEATHER - 5) {
                        weather.add(new Particle(
                                Particle.RAIN, rnd.nextInt(800), 40,
                                -0.5, 6.0 + rnd.nextDouble() * 2.0,
                                85, new Color(110, 170, 240), ""
                        ));
                    }
                }
            } else if (season == 1) {
                // Yaz
                if (place == 1 && ticks % 40 == 0) {
                    Color[] bColors = {new Color(255, 215, 40), new Color(255, 145, 50)};
                    weather.add(new Particle(
                            Particle.BUTTERFLY, 60 + rnd.nextInt(680), 110 + rnd.nextInt(380),
                            (rnd.nextBoolean() ? 1 : -1) * 1.2, 0.1,
                            160, bColors[rnd.nextInt(bColors.length)], ""
                    ));
                } else if (place == 2 && ticks % 5 == 0) {
                    // Şehir meydanı: fıskiye su damlaları
                    double vx = -1.8 + rnd.nextDouble() * 3.6;
                    double vy = -3.0 - rnd.nextDouble() * 2.0;
                    weather.add(new Particle(
                            Particle.SPARK, 650, 150,
                            vx, vy, 26, new Color(120, 200, 255), ""
                    ));
                }
            } else if (season == 2) {
                // Sonbahar: her ~6 tick'te bir yaprak
                if (ticks % 6 == 0) {
                    Color[] leafColors = {
                        new Color(225, 110, 35),
                        new Color(200, 60, 40),
                        new Color(235, 175, 45)
                    };
                    double vx = (place == 1) ? (2.4 + rnd.nextDouble() * 1.8) : (-0.3 + rnd.nextDouble() * 0.6);
                    double vy = (place == 1) ? (1.0 + rnd.nextDouble() * 0.8) : (1.1 + rnd.nextDouble() * 1.0);
                    weather.add(new Particle(
                            Particle.LEAF, rnd.nextInt(800), 40,
                            vx, vy, 150 + rnd.nextInt(120),
                            leafColors[rnd.nextInt(leafColors.length)], ""
                    ));
                }
            } else if (season == 3) {
                // Park 12: Köy evi bacasından duman (kar kotayı doldurmadan önce)
                if (place == 2 && ticks % 14 == 0 && weather.size() < MAX_WEATHER) {
                    weather.add(new Particle(
                            Particle.SMOKE, 698, 102,
                            0.3, -0.8, 70, new Color(215, 215, 225), ""
                    ));
                }
                // Kış: her tick 1-2 kar tanesi
                int snowLimit = (place == 2) ? (MAX_WEATHER - 5) : MAX_WEATHER;
                int count = (place == 1) ? 1 : (1 + rnd.nextInt(2));
                for (int i = 0; i < count && weather.size() < snowLimit; i++) {
                    double vx = (place == 1) ? (1.2 + rnd.nextDouble()) : (-0.3 + rnd.nextDouble() * 0.6);
                    double vy = 0.8 + rnd.nextDouble() * 1.4;
                    weather.add(new Particle(
                            Particle.SNOW, rnd.nextInt(800), 40,
                            vx, vy, 240 + rnd.nextInt(120), Color.WHITE, ""
                    ));
                }
            } else if (season == 4) {
                // Gece festivali
                if (place == 0 && weather.size() < 15) {
                    weather.add(new Particle(
                            Particle.FIREFLY, 30 + rnd.nextInt(740), 90 + rnd.nextInt(460),
                            -0.4 + rnd.nextDouble() * 0.8, -0.4 + rnd.nextDouble() * 0.8,
                            180 + rnd.nextInt(160), new Color(210, 255, 90), ""
                    ));
                } else if (place == 1 && ticks % 10 == 0) {
                    // Yıldızlı kamp: kamp ateşinden kıvılcım
                    weather.add(new Particle(
                            Particle.SPARK, 130 + rnd.nextInt(16), 470,
                            -0.6 + rnd.nextDouble() * 1.2, -2.5 - rnd.nextDouble() * 1.5,
                            35, new Color(255, 190, 50), ""
                    ));
                } else if (place == 2 && ticks % 90 == 0 && celebrateTicks == 0) {
                    // Festival meydanı: arada bir renkli havai fişek
                    spawnFireworkBurst(120 + rnd.nextInt(560), 100 + rnd.nextInt(110));
                }
            }
        }

        // Iterator ile ömrü biten parçacıkları güvenli silme
        Iterator<Particle> it = weather.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            if (!p.update()) {
                it.remove();
                if (season == 2) {
                    fallenLeaves.add(new Point(20 + rnd.nextInt(760), 100 + rnd.nextInt(460)));
                    if (fallenLeaves.size() > 40) {
                        fallenLeaves.remove(0);
                    }
                }
            }
        }

        // Kış sahnelerinde hareket ederken ayak izi bırakma
        if (season == 3 && playerMoving && ticks % 8 == 0) {
            footprints.add(new Point(playerX, playerY + 40));
            if (footprints.size() > MAX_FOOTPRINTS) {
                footprints.remove(0);
            }
        }
    }

    private void spawnFireworkBurst(int fx, int fy) {
        Color[] fwColors = {
            new Color(255, 85, 85),
            new Color(255, 220, 60),
            new Color(80, 225, 255),
            new Color(110, 245, 130),
            new Color(240, 115, 255),
            new Color(255, 155, 55)
        };
        Color fc = fwColors[rnd.nextInt(fwColors.length)];
        for (int i = 0; i < 12 && weather.size() < MAX_WEATHER; i++) {
            double angle = (Math.PI * 2 * i) / 12.0 + rnd.nextDouble() * 0.15;
            double spd = 1.4 + rnd.nextDouble() * 2.2;
            weather.add(new Particle(
                    Particle.FIREWORK, fx, fy,
                    Math.cos(angle) * spd, Math.sin(angle) * spd,
                    50 + rnd.nextInt(25), fc, ""
            ));
        }
    }

    public void drawGround(Graphics g, int width, int height) {
        // 1. Ana zemin
        g.setColor(GROUND_COLORS[season]);
        g.fillRect(0, 0, width, height);

        if (parkNumber == 5) {
            g.setColor(new Color(125, 200, 110));
            g.fillRect(0, 0, width, height);
        } else if (parkNumber == 6) {
            g.setColor(new Color(205, 205, 200));
            g.fillRect(0, 0, width, height);
            g.setColor(new Color(185, 185, 180));
            for (int gx = 0; gx < width; gx += 40) {
                g.drawLine(gx, 0, gx, height);
            }
            for (int gy = 0; gy < height; gy += 40) {
                g.drawLine(0, gy, width, gy);
            }
        }

        // 2. Yol bandı
        int roadHeight = LevelManager.ROAD_BOTTOM - LevelManager.ROAD_TOP;
        g.setColor(ROAD_COLORS[season]);
        g.fillRect(0, LevelManager.ROAD_TOP, width, roadHeight);
        g.setColor(new Color(0, 0, 0, 35));
        g.drawLine(0, LevelManager.ROAD_TOP, width, LevelManager.ROAD_TOP);
        g.drawLine(0, LevelManager.ROAD_BOTTOM, width, LevelManager.ROAD_BOTTOM);

        // 3. Sonbahar birikmiş yaprakları
        if (season == 2) {
            Color[] leafColors = {
                new Color(215, 100, 30, 180),
                new Color(185, 55, 35, 180),
                new Color(225, 165, 45, 180)
            };
            for (int i = 0; i < fallenLeaves.size(); i++) {
                Point pt = fallenLeaves.get(i);
                g.setColor(leafColors[i % leafColors.length]);
                g.fillOval(pt.x, pt.y, 10, 6);
            }
        }

        // 4. Kış solan ayak izleri
        if (season == 3) {
            int size = footprints.size();
            for (int i = 0; i < size; i++) {
                Point pt = footprints.get(i);
                int alpha = 30 + (i * 130) / Math.max(1, size);
                g.setColor(new Color(130, 155, 185, alpha));
                g.fillOval(pt.x + 6, pt.y, 7, 5);
                g.fillOval(pt.x + 17, pt.y + 3, 7, 5);
            }
        }

        // 5. 15 parka özel durağan ve ticks tabanlı hareketli öğeler
        switch (parkNumber) {
            case 1: {
                // İlkbahar - Çiçekli park
                int[][] trees = {{55, 115}, {710, 120}, {70, 490}, {700, 480}};
                for (int[] t : trees) {
                    g.setColor(new Color(115, 75, 45));
                    g.fillRect(t[0] + 18, t[1] + 28, 12, 26);
                    g.setColor(TREE_COLORS[0]);
                    g.fillOval(t[0], t[1], 48, 38);
                }
                // Bank
                g.setColor(new Color(145, 95, 50));
                g.fillRect(340, 110, 80, 16);
                g.fillRect(350, 126, 8, 8);
                g.fillRect(402, 126, 8, 8);
                // İki lale tarhı ve sallanan çiçekler
                g.setColor(new Color(95, 165, 85));
                g.fillOval(180, 485, 110, 40);
                g.fillOval(490, 485, 110, 40);
                int sway = (int) (Math.sin(ticks * 0.08) * 3);
                Color[] flowerColors = {Color.RED, Color.YELLOW, new Color(255, 105, 180)};
                for (int i = 0; i < 6; i++) {
                    int fx1 = 195 + i * 16;
                    g.setColor(new Color(45, 130, 50));
                    g.drawLine(fx1, 508, fx1 + sway, 496);
                    g.setColor(flowerColors[i % flowerColors.length]);
                    g.fillOval(fx1 + sway - 4, 490, 8, 8);

                    int fx2 = 505 + i * 16;
                    g.setColor(new Color(45, 130, 50));
                    g.drawLine(fx2, 508, fx2 - sway, 496);
                    g.setColor(flowerColors[(i + 1) % flowerColors.length]);
                    g.fillOval(fx2 - sway - 4, 490, 8, 8);
                }
                break;
            }
            case 2: {
                // İlkbahar - Göl kenarı
                g.setColor(new Color(75, 165, 220));
                g.fillOval(520, 95, 250, 130);
                int r = 10 + (ticks % 45);
                int alpha = Math.max(20, 200 - (ticks % 45) * 4);
                g.setColor(new Color(220, 245, 255, alpha));
                g.drawOval(620 - r / 2, 150 - r / 4, r, r / 2);
                int duckX = 560 + (int) ((Math.sin(ticks * 0.02) + 1) * 65);
                g.setColor(new Color(245, 210, 60));
                g.fillOval(duckX, 148, 20, 12);
                g.fillOval(duckX + 14, 142, 10, 10);
                g.setColor(Color.ORANGE);
                g.fillRect(duckX + 22, 146, 5, 3);
                g.setColor(new Color(65, 125, 55));
                for (int i = 0; i < 5; i++) {
                    g.drawLine(530 + i * 8, 215, 526 + i * 8, 190);
                }
                g.setColor(new Color(180, 180, 175));
                for (int i = 0; i < 6; i++) {
                    g.fillOval(80 + i * 50, 480 + (i % 2) * 14, 34, 18);
                }
                break;
            }
            case 3: {
                // İlkbahar - Okul bahçesi
                g.setColor(new Color(220, 195, 165));
                g.fillRect(40, 85, 240, 55);
                g.setColor(new Color(170, 95, 75));
                g.fillRect(40, 85, 240, 10);
                g.setColor(Color.DARK_GRAY);
                g.fillRect(670, 105, 8, 55);
                g.setColor(Color.WHITE);
                g.fillRect(645, 95, 42, 26);
                g.setColor(Color.ORANGE);
                g.drawOval(656, 114, 20, 10);
                g.setColor(Color.GRAY);
                g.fillRect(360, 88, 5, 75);
                int wave = (int) (Math.sin(ticks * 0.14) * 4);
                int[] fx = {365, 405, 405, 365};
                int[] fy = {90, 90 + wave, 114 + wave, 114};
                g.setColor(new Color(220, 35, 35));
                g.fillPolygon(fx, fy, 4);
                g.setColor(new Color(100, 160, 225, 160));
                g.fillOval(110, 440, 130, 55);
                int pr = 8 + (ticks % 30);
                g.setColor(new Color(210, 235, 255, 150));
                g.drawOval(175 - pr / 2, 468 - pr / 4, pr, pr / 2);
                break;
            }
            case 4: {
                // Yaz - Sahil
                g.setColor(new Color(55, 160, 225));
                g.fillRect(0, 75, width, 110);
                int waveShift = (int) (Math.sin(ticks * 0.05) * 6);
                g.setColor(new Color(210, 245, 255));
                for (int wx = -20; wx < width + 20; wx += 48) {
                    g.drawArc(wx + waveShift, 170, 44, 18, 0, 180);
                    g.drawArc(wx - waveShift, 125, 40, 14, 0, 180);
                }
                g.setColor(new Color(145, 95, 55));
                g.fillRect(620, 110, 70, 105);
                g.setColor(new Color(110, 70, 35));
                for (int py = 115; py < 210; py += 12) {
                    g.drawLine(620, py, 690, py);
                }
                g.setColor(new Color(65, 185, 225));
                g.fillRect(110, 460, 75, 42);
                g.setColor(new Color(235, 70, 70));
                g.fillOval(160, 435, 58, 58);
                g.setColor(Color.WHITE);
                g.fillOval(182, 457, 14, 14);
                int gullX = (ticks * 2) % (width + 60) - 30;
                int gullY = 105 + (int) (Math.sin(ticks * 0.1) * 8);
                g.setColor(Color.WHITE);
                g.drawArc(gullX, gullY, 14, 10, 0, 160);
                g.drawArc(gullX + 12, gullY, 14, 10, 20, 160);
                for (int i = 0; i < 6; i++) {
                    int alpha = 120 + (int) (Math.sin(ticks * 0.15 + i * 1.3) * 100);
                    g.setColor(new Color(255, 255, 210, Math.max(0, Math.min(255, alpha))));
                    g.fillOval(260 + i * 85, 430 + (i % 3) * 35, 6, 6);
                }
                break;
            }
            case 5: {
                // Yaz - Piknik alanı
                g.setColor(Color.WHITE);
                g.fillRect(100, 430, 120, 80);
                g.setColor(new Color(220, 65, 65));
                for (int rx = 100; rx < 220; rx += 20) {
                    g.fillRect(rx, 430, 10, 80);
                }
                g.setColor(new Color(165, 110, 50));
                g.fillRect(185, 445, 28, 20);
                int[][] trees = {{55, 105}, {690, 110}, {660, 455}};
                for (int[] t : trees) {
                    g.setColor(new Color(115, 75, 45));
                    g.fillRect(t[0] + 20, t[1] + 34, 12, 24);
                    g.setColor(TREE_COLORS[1]);
                    g.fillOval(t[0], t[1], 54, 42);
                }
                int spotShift = (int) (Math.sin(ticks * 0.06) * 5);
                g.setColor(new Color(255, 255, 190, 75));
                g.fillOval(65 + spotShift, 165, 24, 14);
                g.fillOval(680 - spotShift, 175, 26, 16);
                g.fillOval(650 + spotShift, 515, 28, 16);
                break;
            }
            case 6: {
                // Yaz - Şehir meydanı
                g.setColor(new Color(145, 150, 155));
                g.fillOval(600, 105, 100, 100);
                g.setColor(new Color(85, 175, 230));
                g.fillOval(610, 115, 80, 80);
                int fr = 12 + (ticks % 28);
                g.setColor(new Color(220, 245, 255, 160));
                g.drawOval(650 - fr / 2, 155 - fr / 2, fr, fr);
                g.setColor(new Color(135, 90, 50));
                g.fillRect(90, 120, 75, 16);
                g.fillRect(90, 480, 75, 16);
                int p1 = 220 + (int) ((Math.sin(ticks * 0.03) + 1) * 60);
                int p2 = 420 + (int) ((Math.cos(ticks * 0.025) + 1) * 50);
                g.setColor(new Color(120, 125, 135));
                g.fillOval(p1, 470, 14, 10);
                g.fillOval(p2, 160, 14, 10);
                break;
            }
            case 7: {
                // Sonbahar - Orman yolu
                int[][] pines = {{55, 105}, {690, 100}, {65, 455}};
                for (int[] p : pines) {
                    g.setColor(new Color(100, 65, 35));
                    g.fillRect(p[0] + 18, p[1] + 45, 10, 18);
                    g.setColor(new Color(45, 105, 55));
                    int[] px = {p[0] + 23, p[0], p[0] + 46};
                    int[] py = {p[1], p[1] + 48, p[1] + 48};
                    g.fillPolygon(px, py, 3);
                }
                int[][] oaks = {{160, 115}, {680, 455}};
                for (int[] o : oaks) {
                    g.setColor(new Color(110, 70, 40));
                    g.fillRect(o[0] + 20, o[1] + 30, 12, 24);
                    g.setColor(TREE_COLORS[2]);
                    g.fillOval(o[0], o[1], 52, 40);
                }
                break;
            }
            case 8: {
                // Sonbahar - Rüzgârlı park
                g.setColor(new Color(130, 85, 45));
                g.fillRect(350, 110, 80, 16);
                g.fillRect(350, 495, 80, 16);
                int bend = (int) (Math.sin(ticks * 0.12) * 10);
                int[][] trees = {{70, 110}, {680, 115}, {80, 465}, {675, 465}};
                for (int[] t : trees) {
                    g.setColor(new Color(105, 65, 35));
                    g.fillRect(t[0] + 18, t[1] + 30, 10, 26);
                    g.setColor(TREE_COLORS[2]);
                    g.fillOval(t[0] + bend, t[1], 48, 36);
                }
                g.setColor(new Color(255, 255, 255, 120));
                for (int i = 0; i < 5; i++) {
                    int wx = (ticks * 9 + i * 170) % (width + 100) - 80;
                    int wy = 110 + i * 95;
                    g.drawLine(wx, wy, wx + 65, wy);
                }
                break;
            }
            case 9: {
                // Sonbahar - Meyve bahçesi
                g.setColor(new Color(145, 95, 50));
                g.fillRect(30, 115, 220, 6);
                for (int fx = 35; fx <= 245; fx += 25) {
                    g.fillRect(fx, 105, 6, 26);
                }
                int[][] trees = {{650, 105}, {80, 445}, {670, 455}};
                for (int[] t : trees) {
                    g.setColor(new Color(110, 70, 40));
                    g.fillRect(t[0] + 20, t[1] + 32, 12, 26);
                    g.setColor(new Color(185, 115, 45));
                    g.fillOval(t[0], t[1], 54, 42);
                    g.setColor(new Color(220, 40, 40));
                    g.fillOval(t[0] + 12, t[1] + 12, 8, 8);
                    g.fillOval(t[0] + 34, t[1] + 18, 8, 8);
                }
                g.setColor(new Color(155, 105, 45));
                g.fillRect(615, 155, 28, 18);
                int cycle = ticks % 120;
                int appleX = (cycle < 40) ? 670 : 670 - (cycle - 40);
                int appleY = (cycle < 40) ? (125 + cycle) : 165;
                g.setColor(new Color(225, 35, 35));
                g.fillOval(appleX, appleY, 10, 10);
                break;
            }
            case 10: {
                // Kış - Karlı park
                int[][] trees = {{60, 105}, {690, 105}, {75, 460}};
                for (int[] t : trees) {
                    g.setColor(new Color(95, 60, 35));
                    g.fillRect(t[0] + 18, t[1] + 44, 10, 18);
                    g.setColor(TREE_COLORS[3]);
                    int[] px = {t[0] + 23, t[0], t[0] + 46};
                    int[] py = {t[1], t[1] + 46, t[1] + 46};
                    g.fillPolygon(px, py, 3);
                    g.setColor(Color.WHITE);
                    int[] sx = {t[0] + 23, t[0] + 11, t[0] + 35};
                    int[] sy = {t[1], t[1] + 20, t[1] + 20};
                    g.fillPolygon(sx, sy, 3);
                }
                g.setColor(Color.WHITE);
                g.fillOval(665, 490, 34, 34);
                g.fillOval(670, 468, 24, 24);
                g.setColor(new Color(180, 200, 220));
                g.drawOval(665, 490, 34, 34);
                g.drawOval(670, 468, 24, 24);
                g.setColor(Color.ORANGE);
                g.fillRect(682, 478, 10, 4);
                g.setColor(Color.BLACK);
                g.fillOval(677, 475, 3, 3);
                g.fillOval(684, 475, 3, 3);
                break;
            }
            case 11: {
                // Kış - Donmuş göl
                g.setColor(new Color(175, 220, 248));
                g.fillOval(500, 95, 260, 130);
                g.setColor(new Color(225, 245, 255));
                g.drawOval(500, 95, 260, 130);
                int glintX = 530 + (ticks * 3) % 190;
                g.setColor(new Color(255, 255, 255, 180));
                g.drawLine(glintX, 130, glintX + 24, 155);
                g.setColor(new Color(165, 55, 45));
                g.fillRect(110, 475, 48, 12);
                g.setColor(Color.DARK_GRAY);
                g.drawLine(105, 492, 162, 492);
                break;
            }
            case 12: {
                // Kış - Köy yolu
                g.setColor(new Color(195, 160, 120));
                g.fillRect(640, 130, 90, 60);
                g.setColor(new Color(140, 65, 50));
                int[] rx = {630, 685, 740};
                int[] ry = {132, 95, 132};
                g.fillPolygon(rx, ry, 3);
                g.setColor(Color.WHITE);
                int[] crx = {645, 685, 725};
                int[] cry = {122, 95, 122};
                g.fillPolygon(crx, cry, 3);
                g.setColor(new Color(120, 60, 50));
                g.fillRect(695, 102, 12, 20);
                g.setColor(new Color(255, 225, 110));
                g.fillRect(660, 148, 22, 20);
                g.setColor(new Color(125, 80, 40));
                for (int i = 0; i < 4; i++) {
                    g.fillOval(580 + i * 11, 178, 12, 10);
                }
                break;
            }
            case 13: {
                // Gece festivali - Fenerli park
                g.setColor(new Color(110, 75, 45));
                g.fillRect(110, 485, 80, 16);
                g.fillRect(600, 485, 80, 16);
                g.setColor(new Color(180, 180, 190));
                g.drawLine(40, 105, width - 40, 105);
                Color[] lColors = {
                    new Color(255, 95, 95), new Color(255, 210, 70),
                    new Color(95, 220, 255), new Color(230, 120, 255)
                };
                for (int i = 0; i < 7; i++) {
                    int lx = 90 + i * 100 + (int) (Math.sin(ticks * 0.08 + i) * 3);
                    int ly = 112;
                    int haloR = 32 + (int) (Math.sin(ticks * 0.1 + i) * 6);
                    int haloAlpha = 60 + (int) (Math.sin(ticks * 0.1 + i) * 25);
                    Color c = lColors[i % lColors.length];
                    g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), haloAlpha));
                    g.fillOval(lx - haloR / 2 + 8, ly - haloR / 2 + 10, haloR, haloR);
                    g.setColor(c);
                    g.fillOval(lx, ly, 16, 20);
                }
                break;
            }
            case 14: {
                // Gece festivali - Yıldızlı kamp
                for (int i = 0; i < 14; i++) {
                    int alpha = 140 + (int) (Math.sin(ticks * 0.12 + i * 1.1) * 100);
                    g.setColor(new Color(255, 255, 210, Math.max(20, Math.min(255, alpha))));
                    g.fillOval(35 + i * 55, 90 + (i % 3) * 22, 4, 4);
                }
                if (ticks % 180 < 25) {
                    int sx = 620 - (ticks % 180) * 8;
                    int sy = 90 + (ticks % 180) * 3;
                    g.setColor(new Color(255, 255, 230, 200));
                    g.drawLine(sx, sy, sx + 22, sy - 8);
                }
                int[] tx1 = {620, 665, 710};
                int[] ty1 = {195, 130, 195};
                g.setColor(new Color(210, 115, 50));
                g.fillPolygon(tx1, ty1, 3);
                g.setColor(new Color(115, 70, 35));
                g.fillRect(65, 480, 42, 12);
                g.fillRect(165, 480, 42, 12);
                int flameH = 22 + (int) (Math.sin(ticks * 0.35) * 6);
                g.setColor(new Color(255, 160, 40, 75));
                g.fillOval(110, 455, 56, 48);
                g.setColor(new Color(255, 110, 30));
                int[] ax = {125, 138, 151};
                int[] ay = {490, 490 - flameH, 490};
                g.fillPolygon(ax, ay, 3);
                g.setColor(Color.YELLOW);
                int[] ix = {131, 138, 145};
                int[] iy = {490, 490 - flameH / 2, 490};
                g.fillPolygon(ix, iy, 3);
                break;
            }
            case 15: {
                // Gece festivali - Festival meydanı
                g.setColor(new Color(95, 65, 120));
                g.fillRect(280, 115, 240, 65);
                g.setColor(new Color(255, 215, 80));
                g.drawRect(280, 115, 240, 65);
                for (int i = 0; i < 6; i++) {
                    boolean lit = ((ticks / 10) + i) % 2 == 0;
                    g.setColor(lit ? Color.YELLOW : new Color(255, 100, 160));
                    g.fillOval(295 + i * 40, 122, 10, 10);
                }
                // Sol ve sağ ipler ile sallanan flamalar
                g.setColor(Color.LIGHT_GRAY);
                g.drawLine(30, 100, 275, 115);
                g.drawLine(525, 115, width - 30, 100);
                int sway = (int) (Math.sin(ticks * 0.1) * 3);
                Color[] fColors = {Color.RED, Color.CYAN, Color.YELLOW, Color.MAGENTA};
                for (int i = 0; i < 5; i++) {
                    int bx = 55 + i * 44;
                    int by = 102 + i * 2;
                    g.setColor(fColors[i % fColors.length]);
                    int[] px = {bx, bx + 18, bx + 9 + sway};
                    int[] py = {by, by + 2, by + 18};
                    g.fillPolygon(px, py, 3);

                    int rbx = width - 73 - i * 44;
                    int rby = 102 + i * 2;
                    g.setColor(fColors[(i + 2) % fColors.length]);
                    int[] rpx = {rbx, rbx + 18, rbx + 9 - sway};
                    int[] rpy = {rby + 2, rby, rby + 18};
                    g.fillPolygon(rpx, rpy, 3);
                }
                break;
            }
            default:
                break;
        }
    }

    public void drawWeather(Graphics g, int width, int height) {
        for (Particle p : weather) {
            p.draw(g);
        }
    }

    public void celebrate() {
        celebrateTicks = 186; // ~3 saniye (62 tick/sn)
        spawnFireworkBurst(180 + rnd.nextInt(440), 110 + rnd.nextInt(130));
    }
}