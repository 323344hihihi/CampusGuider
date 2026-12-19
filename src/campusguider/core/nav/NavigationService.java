package campusguider.core.nav;

import campusguider.core.graph.RoutePath;
import campusguider.core.model.Building;
import campusguider.core.model.CampusWorld;
import campusguider.core.model.Vec2;
import campusguider.core.realtime.BuildingStatus;
import campusguider.core.realtime.RealtimeService;
import campusguider.core.realtime.RealtimeSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 导航服务：串联流程图的“用户输入起终点 → 建筑函数 → 道路函数 → 校园实时信息”。
 */
public final class NavigationService {

    private static final double WALKING_SPEED_M_PER_MIN = 78.0;

    private final CampusWorld world;
    private final BuildingFunctions buildings;
    private final RoadFunctions roads;
    private final RealtimeService realtime;

    public NavigationService(CampusWorld world, BuildingFunctions buildings, RoadFunctions roads,
                             RealtimeService realtime) {
        this.world = world;
        this.buildings = buildings;
        this.roads = roads;
        this.realtime = realtime;
    }

    public CampusWorld world() {
        return world;
    }

    public BuildingFunctions buildings() {
        return buildings;
    }

    public RoadFunctions roads() {
        return roads;
    }

    public RealtimeSnapshot snapshot() {
        return realtime.snapshot();
    }

    /** 根据用户输入的建筑名（支持别名/模糊匹配）生成路线。 */
    public NavigationResult navigate(String startQuery, String endQuery) {
        RealtimeSnapshot snapshot = realtime.snapshot();
        String startText = startQuery == null ? "" : startQuery.trim();
        String endText = endQuery == null ? "" : endQuery.trim();
        if (startText.isEmpty() && endText.isEmpty()) {
            return NavigationResult.failure("请输入起点和终点建筑名称", snapshot);
        }
        Optional<Building> startOpt = buildings.find(startText);
        if (startOpt.isEmpty()) {
            return NavigationResult.failure("未找到起点建筑：“" + startText + "”，请检查名称或试试别名", snapshot);
        }
        Optional<Building> endOpt = buildings.find(endText);
        if (endOpt.isEmpty()) {
            return NavigationResult.failure("未找到终点建筑：“" + endText + "”，请检查名称或试试别名", snapshot);
        }
        Building start = startOpt.get();
        Building end = endOpt.get();

        if (start.id().equals(end.id())) {
            RoutePath trivial = new RoutePath(List.of(start.center()), List.of(), List.of(), 0);
            return NavigationResult.success("起点与终点相同，无需导航", start, end, trivial, snapshot,
                    0, 0, List.of());
        }

        Optional<RoutePath> pathOpt = roads.route(start.center(), end.center());
        if (pathOpt.isEmpty()) {
            return NavigationResult.failure("道路网络暂时无法连接“" + start.name() + "”与“" + end.name() + "”", snapshot);
        }
        RoutePath path = pathOpt.get();
        double meters = roads.toMeters(path.length());
        int minutes = (int) Math.max(1, Math.round(meters / WALKING_SPEED_M_PER_MIN));

        List<String> warnings = new ArrayList<>();
        appendStatusWarning(warnings, "起点", start, snapshot.statusOf(start.id()));
        appendStatusWarning(warnings, "终点", end, snapshot.statusOf(end.id()));
        if (end.category() == Building.Category.DINING && snapshot.statusOf(end.id()).crowdLevel() >= 3) {
            warnings.add("终点当前处于用餐高峰，可考虑错峰前往");
        }

        String message = "从 " + start.name() + " 到 " + end.name() + "：约 " + Math.round(meters)
                + " 米，步行约 " + minutes + " 分钟，经过 " + path.roadIds().size() + " 段道路";
        return NavigationResult.success(message, start, end, path, snapshot, meters, minutes, warnings);
    }

    private void appendStatusWarning(List<String> warnings, String role, Building building, BuildingStatus status) {
        if (!status.open()) {
            warnings.add(role + "「" + building.name() + "」当前可能已关闭（" + status.note() + "）");
        }
    }
}
