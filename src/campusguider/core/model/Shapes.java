package campusguider.core.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 几何工具：把矩形、椭圆、弧形等基础形状统一转换为多边形顶点序列。
 * 统一使用多边形作为建筑/区域轮廓，后续 3D 建模（拉伸/挤出墙体）可直接复用顶点。
 */
public final class Shapes {

    private Shapes() {
    }

    public static List<Vec2> rect(double x, double y, double w, double h) {
        return List.of(new Vec2(x, y), new Vec2(x + w, y), new Vec2(x + w, y + h), new Vec2(x, y + h));
    }

    public static List<Vec2> ellipse(double cx, double cy, double rx, double ry) {
        int n = 40;
        List<Vec2> pts = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            pts.add(new Vec2(cx + Math.cos(a) * rx, cy + Math.sin(a) * ry));
        }
        return pts;
    }

    /**
     * 圆环扇段（用于环廊等弧形建筑）。角度按屏幕坐标系定义：0° 指向东，90° 指向北（向上）。
     */
    public static List<Vec2> arc(double cx, double cy, double inner, double outer, double startDeg, double endDeg) {
        int steps = Math.max(6, (int) Math.abs(endDeg - startDeg) / 4);
        List<Vec2> pts = new ArrayList<>();
        for (int i = 0; i <= steps; i++) {
            double a = Math.toRadians(startDeg + (endDeg - startDeg) * i / steps);
            pts.add(new Vec2(cx + Math.cos(a) * outer, cy - Math.sin(a) * outer));
        }
        for (int i = steps; i >= 0; i--) {
            double a = Math.toRadians(startDeg + (endDeg - startDeg) * i / steps);
            pts.add(new Vec2(cx + Math.cos(a) * inner, cy - Math.sin(a) * inner));
        }
        return pts;
    }

    public static List<Vec2> polygon(double... xy) {
        if (xy.length % 2 != 0) {
            throw new IllegalArgumentException("多边形坐标必须成对出现");
        }
        List<Vec2> pts = new ArrayList<>(xy.length / 2);
        for (int i = 0; i < xy.length; i += 2) {
            pts.add(new Vec2(xy[i], xy[i + 1]));
        }
        return pts;
    }

    /** 射线法判断点是否在多边形内部。 */
    public static boolean contains(List<Vec2> polygon, Vec2 p) {
        boolean inside = false;
        int n = polygon.size();
        for (int i = 0, j = n - 1; i < n; j = i++) {
            Vec2 a = polygon.get(i);
            Vec2 b = polygon.get(j);
            boolean intersect = ((a.y() > p.y()) != (b.y() > p.y()))
                    && (p.x() < (b.x() - a.x()) * (p.y() - a.y()) / (b.y() - a.y() + 1e-12) + a.x());
            if (intersect) {
                inside = !inside;
            }
        }
        return inside;
    }

    /** 多边形重心（面积加权）。 */
    public static Vec2 centroid(List<Vec2> polygon) {
        double a = 0;
        double cx = 0;
        double cy = 0;
        int n = polygon.size();
        for (int i = 0; i < n; i++) {
            Vec2 p = polygon.get(i);
            Vec2 q = polygon.get((i + 1) % n);
            double cross = p.x() * q.y() - q.x() * p.y();
            a += cross;
            cx += (p.x() + q.x()) * cross;
            cy += (p.y() + q.y()) * cross;
        }
        if (Math.abs(a) < 1e-9) {
            // 退化多边形退化为顶点平均
            double sx = 0, sy = 0;
            for (Vec2 p : polygon) {
                sx += p.x();
                sy += p.y();
            }
            return new Vec2(sx / n, sy / n);
        }
        return new Vec2(cx / (3 * a), cy / (3 * a));
    }
}
