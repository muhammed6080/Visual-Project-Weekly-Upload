package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class LevelManager {

    public static final int TOTAL_PARKS = 15;
    public static final int PARKS_PER_TIER = 3;
    public static final int ROAD_TOP = 245;
    public static final int ROAD_BOTTOM = 345;

    private int currentPark;
    private String lastMathCategory;
    private String lastWordCategory;
    private Random rnd;

    public LevelManager() {
        this.rnd = new Random();
        this.currentPark = 1;
        this.lastMathCategory = "";
        this.lastWordCategory = "";
    }

    public void resetToFirstPark() {
        currentPark = 1;
        lastMathCategory = "";
        lastWordCategory = "";
    }

    public int getCurrentPark() {
        return currentPark;
    }

    public boolean hasNextPark() {
        return currentPark < TOTAL_PARKS;
    }

    public void nextPark() {
        if (hasNextPark()) {
            currentPark++;
        }
    }

    public int getTier(int parkNumber) {
        return (parkNumber - 1) / PARKS_PER_TIER + 1;
    }

    public int getTimeLimit(String category, int tier, int wordLength) {
        int base = 40;

        if (category.equals("Toplama") || category.equals("Çıkarma")) {
            base = 45;
        } else if (category.equals("Çarpma") || category.equals("Bölme")) {
            base = 50;
        } else if (category.equals("Karma")) {
            base = 60;
        } else if (category.equals("Harf")) {
            base = 30;
        } else if (category.equals("Kelime")) {
            base = 40 + Math.max(0, wordLength - 3) * 5;
        } else if (category.equals("Yazım") || category.equals("Hata Avı")) {
            base = 40;
        }

        int tierBonus = (3 - tier) * 5;
        return base + tierBonus;
    }

    public LevelData generatePark(int parkNumber, int fieldWidth, int fieldHeight, int hudHeight) {
        int tier = getTier(parkNumber);
        boolean isMath = (parkNumber % 2 == 1);

        ArrayList<String> categories = new ArrayList<>();
        if (isMath) {
            categories.add("Toplama");
            if (tier >= 2) {
                categories.add("Çıkarma");
            }
            if (tier >= 3) {
                categories.add("Çarpma");
            }
            if (tier >= 4) {
                categories.add("Bölme");
                categories.add("Karma");
            }
        } else {
            categories.add("Harf");
            categories.add("Kelime");
            if (tier >= 3) {
                categories.add("Yazım");
            }
            if (tier >= 4) {
                categories.add("Hata Avı");
            }
        }

        Collections.shuffle(categories, rnd);

        String lastCategory = isMath ? lastMathCategory : lastWordCategory;
        String category = categories.get(0);

        for (String c : categories) {
            if (!c.equals(lastCategory)) {
                category = c;
                break;
            }
        }

        if (isMath) {
            lastMathCategory = category;
        } else {
            lastWordCategory = category;
        }

        ArrayList<TrashItem> trashItems = new ArrayList<>();
        TrashType[] types = TrashType.values();
        String mode = "";
        String missionTitle = "";
        String missionDescription = "";
        int targetValue = 0;
        String targetWord = "";
        int targetCount = 0;

        if (category.equals("Toplama")) {
            mode = "MATH";
            int minTarget = (tier == 1) ? 10 : (tier == 2 ? 12 : 15);
            int maxTarget = (tier == 1) ? 15 : (tier == 2 ? 18 : 25);
            int maxNum = (tier <= 2) ? 9 : 12;
            int totalNumbers = (tier == 5) ? 7 : 6;

            targetValue = minTarget + rnd.nextInt(maxTarget - minTarget + 1);
            missionTitle = "Toplama";
            missionDescription = "Sonucu " + targetValue + " yap";

            boolean useThree = (tier >= 3 && rnd.nextBoolean()) || (targetValue > maxNum * 2);
            ArrayList<Integer> nums = new ArrayList<>();

            if (useThree) {
                int minA = Math.max(1, targetValue - 2 * maxNum);
                int maxA = Math.min(maxNum, targetValue - 2);
                int a = minA + rnd.nextInt(maxA - minA + 1);
                int rem = targetValue - a;
                int minB = Math.max(1, rem - maxNum);
                int maxB = Math.min(maxNum, rem - 1);
                int b = minB + rnd.nextInt(maxB - minB + 1);
                int c = rem - b;
                nums.add(a);
                nums.add(b);
                nums.add(c);
            } else {
                int minA = Math.max(1, targetValue - maxNum);
                int maxA = Math.min(maxNum, targetValue - 1);
                int a = minA + rnd.nextInt(maxA - minA + 1);
                int b = targetValue - a;
                nums.add(a);
                nums.add(b);
            }

            while (nums.size() < totalNumbers) {
                nums.add(1 + rnd.nextInt(maxNum));
            }

            for (int n : nums) {
                trashItems.add(new TrashItem(0, 0, "" + n, types[trashItems.size() % 4], false, "NUMBER", n));
            }
            for (int i = 0; i < 2; i++) {
                trashItems.add(new TrashItem(0, 0, "+", types[trashItems.size() % 4], false, "OPERATOR", 0));
            }

        } else if (category.equals("Çıkarma")) {
            mode = "MATH";
            int minTarget = (tier == 2) ? 3 : 5;
            int maxTarget = (tier == 2) ? 8 : 12;
            int totalNumbers = (tier == 5) ? 7 : 6;

            targetValue = minTarget + rnd.nextInt(maxTarget - minTarget + 1);
            missionTitle = "Çıkarma";
            missionDescription = "Sonucu " + targetValue + " yap";

            boolean useThree = (tier >= 3 && rnd.nextBoolean());
            ArrayList<Integer> nums = new ArrayList<>();

            if (useThree) {
                int maxTotalSub = 20 - targetValue;
                int totalSub = 2 + rnd.nextInt(maxTotalSub - 1);
                int b = 1 + rnd.nextInt(totalSub - 1);
                int c = totalSub - b;
                int a = targetValue + totalSub;
                nums.add(a);
                nums.add(b);
                nums.add(c);
            } else {
                int b = 1 + rnd.nextInt(20 - targetValue);
                int a = targetValue + b;
                nums.add(a);
                nums.add(b);
            }

            while (nums.size() < totalNumbers) {
                nums.add(1 + rnd.nextInt(20));
            }

            for (int n : nums) {
                trashItems.add(new TrashItem(0, 0, "" + n, types[trashItems.size() % 4], false, "NUMBER", n));
            }
            for (int i = 0; i < 2; i++) {
                trashItems.add(new TrashItem(0, 0, "-", types[trashItems.size() % 4], false, "OPERATOR", 0));
            }

        } else if (category.equals("Çarpma")) {
            mode = "MATH";
            int[] targetOptions = (tier == 3) ? new int[]{12, 18, 24} : new int[]{24, 30, 36, 48};
            int totalNumbers = (tier == 5) ? 7 : 6;

            targetValue = targetOptions[rnd.nextInt(targetOptions.length)];
            missionTitle = "Çarpma";
            missionDescription = "Sonucu " + targetValue + " yap";

            boolean useThree = rnd.nextBoolean();
            ArrayList<Integer> nums = new ArrayList<>();

            if (useThree) {
                ArrayList<int[]> triples = new ArrayList<>();
                for (int a = 2; a <= 9; a++) {
                    for (int b = a; b <= 9; b++) {
                        for (int c = b; c <= 9; c++) {
                            if (a * b * c == targetValue) {
                                triples.add(new int[]{a, b, c});
                            }
                        }
                    }
                }
                int[] chosen = triples.get(rnd.nextInt(triples.size()));
                nums.add(chosen[0]);
                nums.add(chosen[1]);
                nums.add(chosen[2]);
            } else {
                ArrayList<int[]> pairs = new ArrayList<>();
                for (int a = 2; a <= 9; a++) {
                    if (targetValue % a == 0) {
                        int b = targetValue / a;
                        if (b >= a && b <= 9) {
                            pairs.add(new int[]{a, b});
                        }
                    }
                }
                int[] chosen = pairs.get(rnd.nextInt(pairs.size()));
                nums.add(chosen[0]);
                nums.add(chosen[1]);
            }

            while (nums.size() < totalNumbers) {
                nums.add(2 + rnd.nextInt(8));
            }

            for (int n : nums) {
                trashItems.add(new TrashItem(0, 0, "" + n, types[trashItems.size() % 4], false, "NUMBER", n));
            }
            for (int i = 0; i < 2; i++) {
                trashItems.add(new TrashItem(0, 0, "x", types[trashItems.size() % 4], false, "OPERATOR", 0));
            }

        } else if (category.equals("Bölme")) {
            mode = "MATH";
            int totalNumbers = (tier == 5) ? 7 : 6;

            targetValue = 2 + rnd.nextInt(8);
            missionTitle = "Bölme";
            missionDescription = "Sonucu " + targetValue + " yap (tam bölme)";

            boolean useThree = rnd.nextBoolean();
            ArrayList<Integer> nums = new ArrayList<>();

            if (useThree) {
                int b = 2 + rnd.nextInt(2);
                int c = 2 + rnd.nextInt(2);
                int a = targetValue * b * c;
                nums.add(a);
                nums.add(b);
                nums.add(c);
            } else {
                int divisor = 2 + rnd.nextInt(8);
                int dividend = targetValue * divisor;
                nums.add(dividend);
                nums.add(divisor);
            }

            while (nums.size() < totalNumbers) {
                nums.add(2 + rnd.nextInt(19));
            }

            for (int n : nums) {
                trashItems.add(new TrashItem(0, 0, "" + n, types[trashItems.size() % 4], false, "NUMBER", n));
            }
            for (int i = 0; i < 2; i++) {
                trashItems.add(new TrashItem(0, 0, ":", types[trashItems.size() % 4], false, "OPERATOR", 0));
            }

        } else if (category.equals("Karma")) {
            mode = "MATH";
            int totalNumbers = (tier == 5) ? 7 : 6;

            targetValue = 10 + rnd.nextInt(11);
            missionTitle = "Karma";
            missionDescription = "Sonucu " + targetValue + " yap, her işaret serbest";

            boolean useThree = rnd.nextBoolean();
            ArrayList<Integer> nums = new ArrayList<>();

            if (useThree) {
                int a = 2 + rnd.nextInt(4);
                int b = 2 + rnd.nextInt(4);
                int prod = a * b;
                nums.add(a);
                nums.add(b);
                if (prod < targetValue) {
                    nums.add(targetValue - prod);
                } else if (prod > targetValue) {
                    nums.add(prod - targetValue);
                }
            } else {
                int a = 2 + rnd.nextInt(targetValue - 3);
                int b = targetValue - a;
                nums.add(a);
                nums.add(b);
            }

            while (nums.size() < totalNumbers) {
                nums.add(1 + rnd.nextInt(15));
            }

            for (int n : nums) {
                trashItems.add(new TrashItem(0, 0, "" + n, types[trashItems.size() % 4], false, "NUMBER", n));
            }
            String[] ops = {"+", "-", "x", ":"};
            for (String op : ops) {
                trashItems.add(new TrashItem(0, 0, op, types[trashItems.size() % 4], false, "OPERATOR", 0));
            }

        } else if (category.equals("Harf")) {
            mode = "WORD";
            int idx = rnd.nextInt(TrashItem.ALPHABET.length() - 1);
            String refLetter = "" + TrashItem.ALPHABET.charAt(idx);
            targetWord = "" + TrashItem.ALPHABET.charAt(idx + 1);
            missionTitle = "Harf";
            missionDescription = "Alfabede " + refLetter + " harfinden sonra gelen harfi bul";

            ArrayList<String> used = new ArrayList<>();
            trashItems.add(new TrashItem(0, 0, targetWord, types[trashItems.size() % 4], true, "LETTER", 0));
            used.add(targetWord);

            while (used.size() < 6) {
                String ch = "" + TrashItem.ALPHABET.charAt(rnd.nextInt(TrashItem.ALPHABET.length()));
                if (!used.contains(ch)) {
                    used.add(ch);
                    trashItems.add(new TrashItem(0, 0, ch, types[trashItems.size() % 4], false, "LETTER", 0));
                }
            }

        } else if (category.equals("Kelime")) {
            mode = "WORD";
            ArrayList<String> wordPool = new ArrayList<>();
            if (tier == 1) {
                wordPool.add("ARI");
                wordPool.add("KUŞ");
                wordPool.add("GÖL");
                wordPool.add("DAL");
                wordPool.add("DAĞ");
                wordPool.add("NAR");
            } else if (tier <= 3) {
                wordPool.add("DOĞA");
                wordPool.add("AĞAÇ");
                wordPool.add("DERE");
                wordPool.add("KAYA");
            } else {
                wordPool.add("ÇEVRE");
                wordPool.add("ORMAN");
                wordPool.add("TOHUM");
                wordPool.add("ÇİÇEK");
                wordPool.add("BULUT");
                wordPool.add("DENİZ");
            }

            Collections.shuffle(wordPool, rnd);
            targetWord = wordPool.get(0);
            missionTitle = "Kelime";
            missionDescription = targetWord + " kelimesini kur";

            ArrayList<String> used = new ArrayList<>();
            for (int i = 0; i < targetWord.length(); i++) {
                String ch = "" + targetWord.charAt(i);
                trashItems.add(new TrashItem(0, 0, ch, types[trashItems.size() % 4], true, "LETTER", 0));
                if (!used.contains(ch)) {
                    used.add(ch);
                }
            }

            int distractorCount = 0;
            while (distractorCount < 4) {
                String ch = "" + TrashItem.ALPHABET.charAt(rnd.nextInt(TrashItem.ALPHABET.length()));
                if (!targetWord.contains(ch) && !used.contains(ch)) {
                    used.add(ch);
                    trashItems.add(new TrashItem(0, 0, ch, types[trashItems.size() % 4], false, "LETTER", 0));
                    distractorCount++;
                }
            }

        } else if (category.equals("Yazım") || category.equals("Hata Avı")) {
            mode = "PICK";
            boolean isYazim = category.equals("Yazım");
            targetCount = 3;
            missionTitle = category;
            missionDescription = isYazim
                    ? "Doğru yazılmış 3 kelimeyi topla"
                    : "Yanlış yazılmış 3 kelimeyi topla";

            ArrayList<String> spellingPool = new ArrayList<>();
            spellingPool.add("Yalnız/Yalnış");
            spellingPool.add("Herkes/Herkez");
            spellingPool.add("Sürpriz/Süpriz");
            spellingPool.add("Şoför/Şöför");
            spellingPool.add("Kirpik/Kiprik");
            spellingPool.add("Eşofman/Eşortman");
            spellingPool.add("Kibrit/Kiprit");
            spellingPool.add("Yanlış/Yanlız");
            spellingPool.add("Orkestra/Okestra");
            spellingPool.add("Tıraş/Traş");

            Collections.shuffle(spellingPool, rnd);

            for (int i = 0; i < 3; i++) {
                String[] pair = spellingPool.get(i).split("/");
                String correctWord = pair[0];
                String wrongWord = pair[1];
                trashItems.add(new TrashItem(0, 0, correctWord, types[trashItems.size() % 4], isYazim, "WORD", 0));
                trashItems.add(new TrashItem(0, 0, wrongWord, types[trashItems.size() % 4], !isYazim, "WORD", 0));
            }
        }

        Collections.shuffle(trashItems, rnd);

        ArrayList<TrashItem> placed = new ArrayList<>();
        int minY = hudHeight + 50;

        for (TrashItem item : trashItems) {
            int maxX = fieldWidth - item.getWidth() - 10;
            int maxY = fieldHeight - item.getHeight() - 10;

            for (int attempt = 0; attempt < 500; attempt++) {
                int rx = 10 + rnd.nextInt(Math.max(1, maxX - 10 + 1));
                int ry = minY + rnd.nextInt(Math.max(1, maxY - minY + 1));

                if (ry + item.getHeight() > ROAD_TOP && ry < ROAD_BOTTOM) {
                    continue;
                }

                item.setPosition(rx, ry);

                boolean overlaps = false;
                for (TrashItem other : placed) {
                    if (item.getBounds().intersects(other.getBounds())) {
                        overlaps = true;
                        break;
                    }
                }

                if (!overlaps) {
                    break;
                }
            }

            placed.add(item);
        }

        return new LevelData(
                parkNumber,
                tier,
                category,
                mode,
                missionTitle,
                missionDescription,
                targetValue,
                targetWord,
                targetCount,
                trashItems
        );
    }

    public LevelData getCurrentPark(int fieldWidth, int fieldHeight, int hudHeight) {
        return generatePark(currentPark, fieldWidth, fieldHeight, hudHeight);
    }
}