package campusguider.core.modeling;

import campusguider.core.model.Bounds;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 渲染无关的场景模型：一组按层级排序的图元 + 图例 + 聚焦包围盒。
 * 平面与未来的立体渲染器共享此类；Mod 也可通过 SceneHook 向其中追加图元。
 */
public final class SceneModel {

    public record LegendEntry(String label, String fill, String stroke) {
    }

    private final String id;
    private final double width;
    private final double height;
    private final String backgroundColor;
    private final List<ScenePrimitive> primitives;
    private final List<LegendEntry> legend;
    private final Bounds worldBounds;
    private final Bounds focusBounds;

    private SceneModel(Builder b) {
        this.id = b.id;
        this.width = b.width;
        this.height = b.height;
        this.backgroundColor = b.backgroundColor;
        List<ScenePrimitive> sorted = new ArrayList<>(b.primitives);
        sorted.sort(Comparator.comparingDouble(ScenePrimitive::z));
        this.primitives = List.copyOf(sorted);
        this.legend = List.copyOf(b.legend);
        this.worldBounds = new Bounds(0, 0, width, height);
        this.focusBounds = b.focusBounds == null ? worldBounds : b.focusBounds;
    }

    public String id() {
        return id;
    }

    public double width() {
        return width;
    }

    public double height() {
        return height;
    }

    public String backgroundColor() {
        return backgroundColor;
    }

    public List<ScenePrimitive> primitives() {
        return primitives;
    }

    public List<LegendEntry> legend() {
        return legend;
    }

    public Bounds worldBounds() {
        return worldBounds;
    }

    public Bounds focusBounds() {
        return focusBounds;
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final String id;
        private double width = 1000;
        private double height = 600;
        private String backgroundColor = "#EEF2EA";
        private final List<ScenePrimitive> primitives = new ArrayList<>();
        private final List<LegendEntry> legend = new ArrayList<>();
        private Bounds focusBounds;

        private Builder(String id) {
            this.id = id;
        }

        public Builder size(double width, double height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public Builder background(String color) {
            this.backgroundColor = color;
            return this;
        }

        public Builder focusBounds(Bounds bounds) {
            this.focusBounds = bounds;
            return this;
        }

        public Builder add(ScenePrimitive primitive) {
            if (primitive != null) {
                primitives.add(primitive);
            }
            return this;
        }

        public Builder addAll(List<? extends ScenePrimitive> items) {
            primitives.addAll(items);
            return this;
        }

        public Builder legend(LegendEntry entry) {
            legend.add(entry);
            return this;
        }

        public SceneModel build() {
            return new SceneModel(this);
        }
    }
}
