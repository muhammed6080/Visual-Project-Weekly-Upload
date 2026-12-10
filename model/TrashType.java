package model;

import java.awt.Color;


public enum TrashType {
    PLASTIC("Plastik", new Color(245, 200, 45)),
    GLASS("Cam", new Color(60, 175, 85)),
    PAPER("Kağıt", new Color(65, 130, 235)),
    ORGANIC("Organik", new Color(150, 95, 55));

    private final String displayName;
    private final Color color;

    private TrashType(String displayName, Color color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Color getColor() {
        return color;
    }
}
