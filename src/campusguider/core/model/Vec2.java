package campusguider.core.model;

/**
 * 二维世界坐标点（x 向东，y 向南，单位：世界单位，默认 1 单位 ≈ 0.8 米，见 CampusWorld#metersPerUnit）。
 * 3D 扩展时可在垂直方向增加 z，本类型保持平面投影坐标的稳定基类。
 */
public record Vec2(double x, double y) {

    public Vec2 add(Vec2 o) {
        return new Vec2(x + o.x, y + o.y);
    }

    public Vec2 sub(Vec2 o) {
        return new Vec2(x - o.x, y - o.y);
    }

    public Vec2 mul(double k) {
        return new Vec2(x * k, y * k);
    }

    public double length() {
        return Math.hypot(x, y);
    }

    public double distance(Vec2 o) {
        return Math.hypot(x - o.x, y - o.y);
    }

    public Vec2 lerp(Vec2 o, double t) {
        return new Vec2(x + (o.x - x) * t, y + (o.y - y) * t);
    }
}
