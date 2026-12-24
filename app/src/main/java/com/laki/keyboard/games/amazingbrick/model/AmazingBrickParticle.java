package com.laki.keyboard.games.amazingbrick.model;

public class AmazingBrickParticle {
    public float x, y, vx, vy, life, maxLife, size;
    public int color;

    public AmazingBrickParticle(float x, float y, float vx, float vy, float life, float size, int color) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.size = size;
        this.color = color;
    }
}


