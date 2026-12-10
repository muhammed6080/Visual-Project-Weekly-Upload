package model;

public class LevelEvaluator {

    public static final int ELEMENT_POINTS = 10;
    public static final int STAR_POINTS = 20;
    public static final int CLEANUP_POINTS = 5;
    public static final int BONUS_PER_SECOND = 2;
    public static final int MASTER_BONUS = 10;
    public static final int NO_ADJUST_BONUS = 10;
    public static final int STREAK_BONUS = 5;

    public LevelEvaluator() {
    }

    public int calculateStars(int mistakes, int usedSeconds, int timeLimit) {
        int stars = 1;
        if (mistakes <= 1) {
            stars++;
        }
        if (usedSeconds * 2 <= timeLimit) {
            stars++;
        }
        return stars;
    }

    public int chainPoints(int elementCount) {
        return elementCount * ELEMENT_POINTS;
    }

    public int masterBonus(int numberCount) {
        return (numberCount >= 3) ? MASTER_BONUS : 0;
    }

    public int noAdjustBonus(int adjustCount) {
        return (adjustCount == 0) ? NO_ADJUST_BONUS : 0;
    }

    public int cleanBonus(int remainingSeconds) {
        return remainingSeconds * BONUS_PER_SECOND;
    }

    public int starPoints(int stars) {
        return stars * STAR_POINTS;
    }

    public String getHint(int code, String category, String nextLetter) {
        switch (code) {
            case TaskChain.NEED_NUMBER:
                return "Önce bir sayı topla!";
            case TaskChain.NEED_OPERATOR:
                return "Şimdi bir işaret topla!";
            case TaskChain.NOT_EXACT:
                return "Bu bölme tam çıkmıyor, başka sayı dene!";
            case TaskChain.NEGATIVE:
                return "Sonuç eksiye düşmesin, daha küçük bir sayı dene!";
            case TaskChain.OVER_TARGET:
                return "Bu sayı hedefi geçiriyor, başka sayı dene!";
            case TaskChain.WRONG_LETTER:
                return "Sırada " + nextLetter + " harfi var!";
            case TaskChain.NOT_TARGET:
                if ("Yazım".equals(category)) {
                    return "Bu kelime yanlış yazılmış, doğrusunu bul!";
                }
                return "Bu kelime doğru yazılmış, yanlışı ara!";
            default:
                return "Tekrar dene!";
        }
    }

    public int skillForCategory(String category, String op) {
        if (op != null) {
            if (op.equals("+")) {
                return UserProfile.SKILL_PLUS;
            } else if (op.equals("-")) {
                return UserProfile.SKILL_MINUS;
            } else if (op.equals("x")) {
                return UserProfile.SKILL_TIMES;
            } else if (op.equals(":")) {
                return UserProfile.SKILL_DIVIDE;
            }
        }

        if (category != null) {
            if (category.equals("Harf")) {
                return UserProfile.SKILL_LETTER;
            } else if (category.equals("Kelime")) {
                return UserProfile.SKILL_WORD;
            } else if (category.equals("Yazım") || category.equals("Hata Avı")) {
                return UserProfile.SKILL_SPELL;
            }
        }

        return -1;
    }

    public String getDecayFact(TrashType type) {
        if (type == null) {
            return "";
        }
        switch (type) {
            case PLASTIC:
                return "Plastik şişe doğada yaklaşık 450 yılda çözünür.";
            case GLASS:
                return "Cam şişe doğada yaklaşık 4000 yılda çözünür.";
            case PAPER:
                return "Kağıt doğada birkaç ayda çözünür.";
            case ORGANIC:
                return "Organik atık doğada birkaç haftada çözünür.";
            default:
                return "";
        }
    }
}