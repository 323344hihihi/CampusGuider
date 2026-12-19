package campusguider.core.modeling;

import campusguider.core.model.Vec2;

import java.util.List;

/**
 * 面状图元：建筑轮廓、绿地、广场、标记点等。
 * baseZ / height 采用与建筑一致的“米”语义，供后续 3D 网体构建直接挤出。
 */
public record PolygonPrimitive(String id, List<Vec2> footprint, double baseZ, double height,
                               String fill, String stroke, float strokeWidth, float opacity, double layer)
        implements ScenePrimitive {

    public PolygonPrimitive {
        footprint = List.copyOf(footprint);
    }

    @Override
    public double z() {
        return layer;
    }
}
