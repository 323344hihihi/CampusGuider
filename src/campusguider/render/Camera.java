package campusguider.render;

import campusguider.core.model.Bounds;
import campusguider.core.model.Vec2;

/** 视图相机：维护世界坐标到屏幕坐标的平移与缩放。 */
public final class Camera {

    private static final double MIN_SCALE = 0.25;
    private static final double MAX_SCALE = 12.0;

    private double scale = 1.0;
    private double offsetX = 0;
    private double offsetY = 0;

    public double scale() {
        return scale;
    }

    public double toScreenX(double worldX) {
        return worldX * scale + offsetX;
    }

    public double toScreenY(double worldY) {
        return worldY * scale + offsetY;
    }

    public Vec2 toWorld(double screenX, double screenY) {
        return new Vec2((screenX - offsetX) / scale, (screenY - offsetY) / scale);
    }

    public void pan(double dxScreen, double dyScreen) {
        offsetX += dxScreen;
        offsetY += dyScreen;
    }

    /** 以屏幕某点为锚点缩放（滚轮缩放时保持光标下的世界点不动）。 */
    public void zoomAt(double screenX, double screenY, double factor) {
        Vec2 anchor = toWorld(screenX, screenY);
        scale = clamp(scale * factor);
        offsetX = screenX - anchor.x() * scale;
        offsetY = screenY - anchor.y() * scale;
    }

    /** 让指定世界包围盒完整居中显示在视口内。 */
    public void fit(Bounds bounds, int viewWidth, int viewHeight, double paddingPx) {
        if (viewWidth <= 0 || viewHeight <= 0 || bounds.width() <= 0 || bounds.height() <= 0) {
            return;
        }
        double availW = Math.max(50, viewWidth - paddingPx * 2);
        double availH = Math.max(50, viewHeight - paddingPx * 2);
        scale = clamp(Math.min(availW / bounds.width(), availH / bounds.height()));
        offsetX = viewWidth / 2.0 - bounds.center().x() * scale;
        offsetY = viewHeight / 2.0 - bounds.center().y() * scale;
    }

    private static double clamp(double s) {
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, s));
    }
}
