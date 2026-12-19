package campusguider.core.nav;

import campusguider.core.graph.PathRouter;
import campusguider.core.graph.RoadGraph;
import campusguider.core.graph.RoutePath;
import campusguider.core.model.CampusWorld;
import campusguider.core.model.Vec2;

import java.util.Optional;

/**
 * 道路函数（流程图节点）：维护道路图网络，并根据起终点坐标计算可行走路线。
 */
public final class RoadFunctions {

    private final CampusWorld world;
    private final RoadGraph graph;
    private final PathRouter router;

    public RoadFunctions(CampusWorld world, PathRouter router) {
        this.world = world;
        this.graph = RoadGraph.build(world.roads());
        this.router = router;
    }

    public RoadGraph graph() {
        return graph;
    }

    public Optional<RoutePath> route(Vec2 from, Vec2 to) {
        return router.findPath(graph, from, to);
    }

    public double toMeters(double worldUnits) {
        return worldUnits * world.metersPerUnit();
    }
}
