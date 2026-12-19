package campusguider.core.graph;

import campusguider.core.model.Vec2;

import java.util.Optional;

/**
 * 寻路算法扩展点。当前默认实现为 DijkstraRouter；
 * 后续可替换为 A*、考虑实时人流/拥堵的加权最短路等实现。
 */
public interface PathRouter {

    Optional<RoutePath> findPath(RoadGraph graph, Vec2 from, Vec2 to);
}
