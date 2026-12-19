package campusguider.core.model;

/**
 * 三维世界坐标点。平面阶段仅使用 x/y，z 预留给后续立体建模（高度、楼层、挤出）。
 */
public record Vec3(double x, double y, double z) {

    public Vec3(Vec2 p, double z) {
        this(p.x(), p.y(), z);
    }

    public Vec2 xy() {
        return new Vec2(x, y);
    }
}
