package model;

public class UserProfile {

    public static final int SKILL_COUNT = 7;
    public static final int SKILL_PLUS = 0;
    public static final int SKILL_MINUS = 1;
    public static final int SKILL_TIMES = 2;
    public static final int SKILL_DIVIDE = 3;
    public static final int SKILL_LETTER = 4;
    public static final int SKILL_WORD = 5;
    public static final int SKILL_SPELL = 6;

    private String username;
    private int totalScore;
    private int plasticCount;
    private int glassCount;
    private int paperCount;
    private int organicCount;
    private int highestPark;
    private int bestScore;
    private String skills;

    public UserProfile(String username, int totalScore, int plasticCount, int glassCount, int paperCount, int organicCount, int highestPark, int bestScore, String skills) {
        this.username = username;
        this.totalScore = totalScore;
        this.plasticCount = plasticCount;
        this.glassCount = glassCount;
        this.paperCount = paperCount;
        this.organicCount = organicCount;
        this.highestPark = highestPark;
        this.bestScore = bestScore;
        if (skills == null || skills.length() != SKILL_COUNT) {
            this.skills = "0000000"; // 1010000
        } else {
            this.skills = skills;
        }

    }

    public String getUsername() {
        return username;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getPlasticCount() {
        return plasticCount;
    }

    public int getGlassCount() {
        return glassCount;
    }

    public int getPaperCount() {
        return paperCount;
    }

    public int getOrganicCount() {
        return organicCount;
    }

    public int getHighestPark() {
        return highestPark;
    }

    public int getBestScore() {
        return bestScore;
    }

    public String getSkills() {
        return skills;
    }

    public int getTotalRecycled() {
        return glassCount + plasticCount + organicCount + paperCount;
    }
    // trashtype dosyamızdaki verileri çekerek toplanan atıklara göre artırma yaptım
    public void addRecycledItem(TrashType type) {
        if (type == TrashType.PLASTIC) {
            plasticCount++;
        } else if (type == TrashType.GLASS) {
            glassCount++;
        } else if (type == TrashType.PAPER) {
            paperCount++;
        } else if (type == TrashType.ORGANIC) {
            organicCount++;
        }
    }

    public void addScore(int points) {
        totalScore += points;
    }

    public void updateHighestPark(int park) {
        if (park > highestPark) {
            highestPark = park;
        }
    }

    public void updateBestScore(int score) {
        if (score > bestScore) {
            bestScore = score;
        }
    }

    public boolean hasSkill(int index) {
        if (index < 0 || index >= SKILL_COUNT) {
            return false;
        }
        return skills.charAt(index) == '1';
    }

    public void unlockSkill(int index) {
        if (index < 0 || index >= SKILL_COUNT) {
            return;
        }
        // burada string değişmediği için substring metoduyla böl birleştir yaptım
        skills = skills.substring(0, index) + "1" + skills.substring(index + 1);
    }

    public int getSkillCount() {
        int count = 0;
        for (int i = 0; i < skills.length(); i++) {
            if (skills.charAt(i) == '1') {
                count++;
            }
        }
        return count;
    }
    // mesela toplama ve çarpma açık 1010000 açık skillere bakar onların sayısını döndürür
}
