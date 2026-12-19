package campusguider.render;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

/**
 * Player 操作系统（流程图右上角）：为画布提供视口操作——
 * 左键拖拽移动视角、滚轮以光标为中心缩放、双击自适应全图。
 */
public final class Player extends MouseAdapter {

    private final Canvas canvas;
    private final Camera camera;
    private Point lastDrag;

    public Player(Canvas canvas) {
        this.canvas = canvas;
        this.camera = canvas.camera();
    }

    public void install(JComponent target) {
        target.addMouseListener(this);
        target.addMouseMotionListener(this);
        target.addMouseWheelListener(this);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e)) {
            lastDrag = e.getPoint();
            canvas.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (lastDrag == null) {
            return;
        }
        int dx = e.getX() - lastDrag.x;
        int dy = e.getY() - lastDrag.y;
        camera.pan(dx, dy);
        lastDrag = e.getPoint();
        canvas.repaint();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        lastDrag = null;
        canvas.setCursor(Cursor.getDefaultCursor());
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
            canvas.fitAll();
        }
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        double factor = Math.pow(1.12, -e.getPreciseWheelRotation());
        camera.zoomAt(e.getX(), e.getY(), factor);
        canvas.repaint();
    }
}
