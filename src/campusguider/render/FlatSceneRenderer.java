package campusguider.render;

import campusguider.core.model.Vec2;
import campusguider.core.modeling.LabelPrimitive;
import campusguider.core.modeling.LinePrimitive;
import campusguider.core.modeling.PolygonPrimitive;
import campusguider.core.modeling.SceneModel;
import campusguider.core.modeling.ScenePrimitive;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.util.List;

/** Java2D 平面渲染器：把 SceneModel 中的图元按 z 序绘制到画布，并叠加图例与指北针。 */
public final class FlatSceneRenderer implements SceneRenderer {

    private static final Font UI_FONT = new Font("Microsoft YaHei", Font.PLAIN, 12);

    private static final double GRID_MINOR = 50;
    private static final double GRID_MAJOR = 100;

    @Override
    public void render(Graphics2D g, SceneModel scene, Camera camera, int width, int height) {
        render(g, scene, camera, width, height, true);
    }

    @Override
    public void render(Graphics2D g, SceneModel scene, Camera camera, int width, int height, boolean showGrid) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        if (scene == null) {
            g2.setColor(new Color(0xE9F0E4));
            g2.fillRect(0, 0, width, height);
            g2.setColor(new Color(0x4B5563));
            g2.setFont(UI_FONT.deriveFont(15f));
            String text = "正在加载校园地图…";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (width - fm.stringWidth(text)) / 2, height / 2);
            g2.dispose();
            return;
        }

        g2.setColor(parseColor(scene.backgroundColor(), 1f));
        g2.fillRect(0, 0, width, height);

        for (ScenePrimitive primitive : scene.primitives()) {
            if (primitive instanceof PolygonPrimitive p) {
                drawPolygon(g2, p, camera, scene);
            } else if (primitive instanceof LinePrimitive l) {
                drawLine(g2, l, camera, scene);
            } else if (primitive instanceof LabelPrimitive t) {
                drawLabel(g2, t, camera);
            }
        }

        if (showGrid) {
            drawGrid(g2, camera, width, height);
        }
        if (width > 620 && height > 380) {
            drawLegend(g2, scene, width, height);
            drawCompass(g2, width, height);
        }
        g2.dispose();
    }

    /** 对齐网格：细线每 50 世界单位、粗线每 100 单位，并在上/左侧标注坐标。 */
    private void drawGrid(Graphics2D g2, Camera camera, int width, int height) {
        Vec2 topLeft = camera.toWorld(0, 0);
        Vec2 bottomRight = camera.toWorld(width, height);
        double startX = Math.floor(topLeft.x() / GRID_MINOR) * GRID_MINOR;
        double startY = Math.floor(topLeft.y() / GRID_MINOR) * GRID_MINOR;
        boolean showLabels = GRID_MAJOR * camera.scale() >= 46;

        g2.setFont(UI_FONT.deriveFont(Font.PLAIN, 10f));
        FontMetrics fm = g2.getFontMetrics();

        for (double x = startX; x <= bottomRight.x(); x += GRID_MINOR) {
            int sx = (int) Math.round(camera.toScreenX(x));
            if (sx < 0 || sx > width) {
                continue;
            }
            boolean major = Math.abs(x % GRID_MAJOR) < 0.001;
            g2.setColor(new Color(30, 58, 95, major ? 58 : 26));
            g2.setStroke(new BasicStroke(major ? 1.15f : 1f));
            g2.drawLine(sx, 0, sx, height);
            if (major && showLabels) {
                drawGridLabel(g2, fm, Long.toString(Math.round(x)), sx + 3, 4);
            }
        }
        for (double y = startY; y <= bottomRight.y(); y += GRID_MINOR) {
            int sy = (int) Math.round(camera.toScreenY(y));
            if (sy < 0 || sy > height) {
                continue;
            }
            boolean major = Math.abs(y % GRID_MAJOR) < 0.001;
            g2.setColor(new Color(30, 58, 95, major ? 58 : 26));
            g2.setStroke(new BasicStroke(major ? 1.15f : 1f));
            g2.drawLine(0, sy, width, sy);
            if (major && showLabels) {
                drawGridLabel(g2, fm, Long.toString(Math.round(y)), 4, sy + 2);
            }
        }
    }

    private void drawGridLabel(Graphics2D g2, FontMetrics fm, String text, int x, int y) {
        int tw = fm.stringWidth(text);
        int th = fm.getHeight();
        g2.setColor(new Color(255, 255, 255, 185));
        g2.fillRoundRect(x - 2, y, tw + 6, th, 4, 4);
        g2.setColor(new Color(30, 58, 95, 170));
        g2.drawString(text, x + 1, y + fm.getAscent());
    }

    private void drawPolygon(Graphics2D g2, PolygonPrimitive p, Camera camera, SceneModel scene) {
        List<Vec2> pts = p.footprint();
        if (pts.size() < 3) {
            return;
        }
        Path2D.Double path = new Path2D.Double();
        path.moveTo(camera.toScreenX(pts.get(0).x()), camera.toScreenY(pts.get(0).y()));
        for (int i = 1; i < pts.size(); i++) {
            path.lineTo(camera.toScreenX(pts.get(i).x()), camera.toScreenY(pts.get(i).y()));
        }
        path.closePath();

        if (p.fill() != null && p.opacity() > 0) {
            g2.setColor(parseColor(p.fill(), p.opacity()));
            g2.fill(path);
        }
        if (p.stroke() != null && p.strokeWidth() > 0) {
            g2.setColor(parseColor(p.stroke(), 1f));
            g2.setStroke(new BasicStroke(p.strokeWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(path);
        }
    }

    private void drawLine(Graphics2D g2, LinePrimitive l, Camera camera, SceneModel scene) {
        List<Vec2> pts = l.points();
        if (pts.size() < 2) {
            return;
        }
        Path2D.Double path = new Path2D.Double();
        path.moveTo(camera.toScreenX(pts.get(0).x()), camera.toScreenY(pts.get(0).y()));
        for (int i = 1; i < pts.size(); i++) {
            path.lineTo(camera.toScreenX(pts.get(i).x()), camera.toScreenY(pts.get(i).y()));
        }
        float strokeWidth = (float) Math.max(1.0, l.width() * camera.scale());
        float[] dash = switch (l.style()) {
            case SOLID -> null;
            case DASHED -> new float[]{10f, 7f};
            case DOTTED -> new float[]{2.5f, 5f};
        };
        Stroke stroke = dash == null
                ? new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
                : new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, dash, 0f);
        g2.setStroke(stroke);
        g2.setColor(parseColor(l.color(), l.opacity()));
        g2.draw(path);
    }

    private void drawLabel(Graphics2D g2, LabelPrimitive label, Camera camera) {
        float size = clamp((float) (label.fontSize() * camera.scale()), 8.0f, 42.0f);
        Font font = UI_FONT.deriveFont(label.bold() ? Font.BOLD : Font.PLAIN, size);
        g2.setFont(font);
        FontRenderContext frc = g2.getFontRenderContext();
        String[] lines = label.text().split("\n");
        double sx = camera.toScreenX(label.pos().x());
        double sy = camera.toScreenY(label.pos().y());
        double lineHeight = font.getLineMetrics("国", frc).getHeight() * 1.02;
        double totalHeight = lineHeight * lines.length;
        double firstBaseline = sy - totalHeight / 2.0 + font.getLineMetrics("国", frc).getAscent();

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            GlyphVector gv = font.createGlyphVector(frc, line);
            double textWidth = gv.getLogicalBounds().getWidth();
            double x = switch (label.align()) {
                case CENTER -> sx - textWidth / 2.0;
                case LEFT -> sx;
                case RIGHT -> sx - textWidth;
            };
            double baseline = firstBaseline + i * lineHeight;
            Shape outline = gv.getOutline((float) x, (float) baseline);
            if (label.halo()) {
                g2.setColor(new Color(255, 255, 255, 215));
                float haloWidth = Math.max(2.2f, size * 0.22f);
                g2.setStroke(new BasicStroke(haloWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(outline);
            }
            g2.setColor(parseColor(label.color(), 1f));
            g2.fill(outline);
        }
    }

    private void drawLegend(Graphics2D g2, SceneModel scene, int width, int height) {
        List<SceneModel.LegendEntry> entries = scene.legend();
        if (entries.isEmpty()) {
            return;
        }
        int rowH = 21;
        int panelW = 132;
        int panelH = entries.size() * rowH + 32;
        int x = width - panelW - 16;
        int y = height - panelH - 16;
        g2.setColor(new Color(255, 255, 255, 226));
        g2.fill(new RoundRectangle2D.Double(x, y, panelW, panelH, 12, 12));
        g2.setColor(new Color(0xBE, 0xC8, 0xD2));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new RoundRectangle2D.Double(x, y, panelW, panelH, 12, 12));

        g2.setFont(UI_FONT.deriveFont(Font.BOLD, 12f));
        g2.setColor(new Color(0x2F3A45));
        g2.drawString("图例", x + 12, y + 19);

        int cy = y + 26;
        for (SceneModel.LegendEntry entry : entries) {
            int swatchX = x + 12;
            int swatchY = cy + 3;
            if (entry.stroke() == null) {
                g2.setColor(parseColor(entry.fill(), 1f));
                g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(swatchX, swatchY + 5, swatchX + 26, swatchY + 5);
            } else {
                g2.setColor(parseColor(entry.fill(), 1f));
                g2.fill(new RoundRectangle2D.Double(swatchX, swatchY, 26, 11, 3, 3));
                g2.setColor(parseColor(entry.stroke(), 1f));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Double(swatchX, swatchY, 26, 11, 3, 3));
            }
            g2.setFont(UI_FONT.deriveFont(11.5f));
            g2.setColor(new Color(0x2F3A45));
            g2.drawString(entry.label(), swatchX + 34, cy + 12);
            cy += rowH;
        }
    }

    private void drawCompass(Graphics2D g2, int width, int height) {
        int cx = width - 42;
        int cy = 44;
        g2.setColor(new Color(255, 255, 255, 215));
        g2.fillOval(cx - 24, cy - 24, 48, 48);
        g2.setColor(new Color(0xC2, 0xCB, 0xD4));
        g2.setStroke(new BasicStroke(1f));
        g2.drawOval(cx - 24, cy - 24, 48, 48);
        Path2D.Double arrow = new Path2D.Double();
        arrow.moveTo(cx, cy - 17);
        arrow.lineTo(cx + 6, cy + 7);
        arrow.lineTo(cx, cy + 2);
        arrow.lineTo(cx - 6, cy + 7);
        arrow.closePath();
        g2.setColor(new Color(0xE8, 0x59, 0x0C));
        g2.fill(arrow);
        g2.setFont(UI_FONT.deriveFont(Font.BOLD, 10f));
        g2.setColor(new Color(0x2F, 0x3A, 0x45));
        g2.drawString("N", cx - 4, cy + 20);
    }

    private static Color parseColor(String hex, float opacity) {
        try {
            String h = hex.trim();
            if (h.startsWith("#")) {
                h = h.substring(1);
            }
            int rgb = Integer.parseInt(h, 16);
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            int a = Math.round(Math.max(0f, Math.min(1f, opacity)) * 255f);
            return new Color(r, g, b, a);
        } catch (Exception e) {
            return new Color(0x88, 0x88, 0x88);
        }
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
