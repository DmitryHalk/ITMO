package com.weblab;

public class Result {
    private final double x;
    private final double y;
    private final double r;
    private final boolean hit;
    private final String time;

    public Result(double x, double y, double r, boolean hit, String time) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.time = time;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getR() { return r; }
    public boolean isHit() { return hit; }
    public String getTime() { return time; }
}
