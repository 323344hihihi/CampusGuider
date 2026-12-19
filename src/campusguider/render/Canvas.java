package campusguider.render;

import campusguider.core.model.Bounds;
import campusguider.core.modeling.SceneModel;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * 画布（流程图中的“画布”节点）：只负责承载 SceneModel 并委托渲染器绘制，
 * 不包含任何业务逻辑；视图操作由 Player 注入。
 */
public final class Canvas extends JPanel {

    private final Camera camera = new Camera();
    private SceneRenderer renderer;
    private SceneModel scene;
    private Bounds pendingFocus;
    private boolean pendingFitAll = true;
    private boolean gridVisible = true;

    public Canvas() {
        this(new FlatSceneRenderer());
    }

    public Canvas(SceneRenderer renderer) {
        this.renderer = renderer;
        setPreferredSize(new Dimension(1080, 660));
        setBackground(new java.awt.Color(0xE9, 0xF0, 0xE4));
        setDoubleBuffered(true);
        new Player(this).install(this);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                applyPendingFit();
            }
        });
    }

    public Camera camera() {
        return camera;
    }

    public SceneRenderer renderer() {
        return renderer;
    }

    public void setRenderer(SceneRenderer renderer) {
        this.renderer = renderer;
        repaint();
    }

    public SceneModel sceneModel() {
        return scene;
    }

    public boolean isGridVisible() {
        return gridVisible;
    }

    /** 显示 / 隐藏对齐网格（每 50 世界单位一条，100 单位加粗并标注坐标）。 */
    public void setGridVisible(boolean gridVisible) {
        if (this.gridVisible != gridVisible) {
            this.gridVisible = gridVisible;
            repaint();
        }
    }

    /**
     * 更新场景。
     *
     * @param scene          新场景模型
     * @param focusOnContent true 时自动缩放到路线/全图范围
     */
    public void setScene(SceneModel scene, boolean focusOnContent) {
        this.scene = scene;
        if (scene == null) {
            repaint();
            return;
        }
        if (getWidth() <= 0 || getHeight() <= 0) {
            if (focusOnContent) {
                pendingFocus = scene.focusBounds();
                pendingFitAll = false;
            }
            repaint();
            return;
        }
        if (focusOnContent) {
            camera.fit(scene.focusBounds(), getWidth(), getHeight(), 52);
        } else if (pendingFitAll) {
            fitAll();
            return;
        }
        repaint();
    }

    public void fitAll() {
        if (scene == null) {
            return;
        }
        if (getWidth() <= 0 || getHeight() <= 0) {
            pendingFitAll = true;
            return;
        }
        pendingFitAll = false;
        pendingFocus = null;
        camera.fit(scene.worldBounds(), getWidth(), getHeight(), 26);
        repaint();
    }

    public void fitFocus() {
        if (scene == null) {
            return;
        }
        if (getWidth() <= 0 || getHeight() <= 0) {
            pendingFocus = scene.focusBounds();
            return;
        }
        camera.fit(scene.focusBounds(), getWidth(), getHeight(), 52);
        repaint();
    }

    private void applyPendingFit() {
        if (scene == null) {
            return;
        }
        if (pendingFocus != null) {
            camera.fit(pendingFocus, getWidth(), getHeight(), 52);
            pendingFocus = null;
            repaint();
        } else if (pendingFitAll) {
            fitAll();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (renderer != null) {
            renderer.render((Graphics2D) g, scene, camera, getWidth(), getHeight(), gridVisible);
        }
    }
}
