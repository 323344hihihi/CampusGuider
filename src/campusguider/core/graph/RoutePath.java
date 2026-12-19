package campusguider.core.graph;

import campusguider.core.model.Vec2;

import java.util.List;

/** 路径计算结果：完整折线（含建筑到道路的接入段）、经过的道路 id 与长度（世界单位）。 */
public record RoutePath(List<Vec2> points, List<String> nodeIds, List<String> roadIds, double length) {

    public RoutePath {
        points = List.copyOf(points);
        nodeIds = List.copyOf(nodeIds);
        roadIds = List.copyOf(roadIds);
    }
}
