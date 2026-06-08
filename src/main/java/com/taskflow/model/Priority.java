package com.taskflow.model;

import java.awt.Color;

public enum Priority {
    LOW("Low", new Color(166, 227, 161)),
    MEDIUM("Medium", new Color(249, 226, 175)),
    HIGH("High", new Color(250, 179, 135)),
    CRITICAL("Critical", new Color(243, 139, 168));

    private final String displayName;
    private final Color color;

    Priority(String displayName, Color color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() { return displayName; }
    public Color getColor() { return color; }

    @Override
    public String toString() { return displayName; }
}
