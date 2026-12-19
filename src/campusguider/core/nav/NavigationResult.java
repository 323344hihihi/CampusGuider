package campusguider.core.nav;

import campusguider.core.graph.RoutePath;
import campusguider.core.model.Building;
import campusguider.core.realtime.RealtimeSnapshot;

import java.util.List;

/** 一次导航请求的结果：路线、起终点、实时快照与提示信息。 */
public record NavigationResult(boolean ok, String message, Building start, Building end, RoutePath route,
                               RealtimeSnapshot snapshot, double meters, int walkMinutes, List<String> warnings) {

    public NavigationResult {
        warnings = warnings == null ? List.of() : List.copyOf(warnings);
    }

    public static NavigationResult failure(String message, RealtimeSnapshot snapshot) {
        return new NavigationResult(false, message, null, null, null, snapshot, 0, 0, List.of());
    }

    public static NavigationResult success(String message, Building start, Building end, RoutePath route,
                                           RealtimeSnapshot snapshot, double meters, int walkMinutes,
                                           List<String> warnings) {
        return new NavigationResult(true, message, start, end, route, snapshot, meters, walkMinutes, warnings);
    }
}
