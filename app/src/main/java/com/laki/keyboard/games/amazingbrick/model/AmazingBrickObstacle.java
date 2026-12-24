package com.laki.keyboard.games.amazingbrick.model;

public class AmazingBrickObstacle {
    public enum Type { GATE, BLOCK }

    public float y;
    public float x; // For BLOCK type
    public float gapX; // For GATE type
    public float gapWidth;
    public float width, height;
    public boolean scored;
    public Type type;
    public int color;

    public AmazingBrickObstacle(Type type, float y, float x, float width, float height, int color) {
        this.type = type;
        this.y = y;
        this.x = x;
        this.width = width;
        this.height = height;
        this.color = color;
        this.scored = false;
    }

    public static AmazingBrickObstacle createGate(float y, float gapX, float gapWidth, float height, int color) {
        AmazingBrickObstacle obs = new AmazingBrickObstacle(Type.GATE, y, 0, 0, height, color);
        obs.gapX = gapX;
        obs.gapWidth = gapWidth;
        return obs;
    }

    public static AmazingBrickObstacle createBlock(float y, float x, float size, int color) {
        return new AmazingBrickObstacle(Type.BLOCK, y, x, size, size, color);
    }
}


