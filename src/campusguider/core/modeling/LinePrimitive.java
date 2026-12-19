package campusguider.core.modeling;

import campusguider.core.model.Vec2;

import java.util.List;

/** 线状图元：道路、路线高亮、接入段等。width 为世界单位宽度。 */
public record LinePrimitive(String id, List<Vec2> points, double width, String color,
                            float opacity, Style style, double layer) implements ScenePrimitive {

    public enum Style {
        SOLID, DASHED, DOTTED
    }

    public LinePrimitive {
        points = List.copyOf(points);
    }

    @Override
    public double z() {
        return layer;
    }
}
