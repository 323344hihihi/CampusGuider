package campusguider.render;

import campusguider.core.modeling.SceneModel;

import java.awt.Graphics2D;

/**
 * 场景渲染器接口。当前实现为 FlatSceneRenderer（Java2D 平面渲染）。
 * 后续可新增 JavaFX / OpenGL / 3D 网格渲染器实现，而无需修改建模与导航模块。
 */
public interface SceneRenderer {

    void render(Graphics2D g, SceneModel scene, Camera camera, int width, int height);

    /** 带对齐网格开关的渲染入口；默认忽略网格，由支持的实现覆盖。 */
    default void render(Graphics2D g, SceneModel scene, Camera camera, int width, int height, boolean showGrid) {
        render(g, scene, camera, width, height);
    }
}
