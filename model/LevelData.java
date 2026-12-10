package model;

import java.util.ArrayList;

 
public class LevelData {
    
    private int parkNumber;
    private int tier;
    private String category;
    private String mode;
    private String missionTitle;
    private  String missionDescription;
    private int targetValue;
    private String targetWord;
    private int targetCount;
    private ArrayList<TrashItem> trashItems;

    public LevelData(int parkNumber, int tier, String category, String mode, String missionTitle, String missionDescription, int targetValue, String targetWord, int targetCount, ArrayList<TrashItem> trashItems) {
        this.parkNumber = parkNumber;
        this.tier = tier;
        this.category = category;
        this.mode = mode;
        this.missionTitle = missionTitle;
        this.missionDescription = missionDescription;
        this.targetValue = targetValue;
        this.targetWord = targetWord;
        this.targetCount = targetCount;
        
        if(trashItems == null){
            this.trashItems = new ArrayList<>();
        }
        else{
            this.trashItems = trashItems;
        }
    }

    public int getParkNumber() {
        return parkNumber;
    }

    public int getTier() {
        return tier;
    }

    public String getCategory() {
        return category;
    }

    public String getMode() {
        return mode;
    }

    public String getMissionTitle() {
        return missionTitle;
    }

    public String getMissionDescription() {
        return missionDescription;
    }

    public int getTargetValue() {
        return targetValue;
    }

    public String getTargetWord() {
        return targetWord;
    }

    public int getTargetCount() {
        return targetCount;
    }

    public ArrayList<TrashItem> getTrashItems() {
        return trashItems;
    }
}
