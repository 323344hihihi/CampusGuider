package campusguider.core.modeling;

import campusguider.core.graph.RoutePath;
import campusguider.core.model.Building;
import campusguider.core.model.CampusWorld;
import campusguider.core.realtime.RealtimeSnapshot;

import java.util.List;

/**
 * 建模输入：静态世界 + 当前路线 + 起终点建筑 + 实时快照 + 扩展钩子。
 * 后续 3D 建模或时间线剧本只需扩展本请求与 ModelBuilder 实现，不影响导航主流程。
 */
public record SceneBuildRequest(CampusWorld world, RoutePath route, Building start, Building end,
                                RealtimeSnapshot snapshot, List<SceneHook> hooks) {

    public SceneBuildRequest {
        hooks = hooks == null ? List.of() : List.copyOf(hooks);
    }

    public static SceneBuildRequest of(CampusWorld world, RealtimeSnapshot snapshot) {
        return new SceneBuildRequest(world, null, null, null, snapshot, List.of());
    }

    public static SceneBuildRequest withRoute(CampusWorld world, RoutePath route, Building start, Building end,
                                              RealtimeSnapshot snapshot, List<SceneHook> hooks) {
        return new SceneBuildRequest(world, route, start, end, snapshot, hooks);
    }
}
