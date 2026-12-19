package campusguider.core.modeling;

import campusguider.core.graph.RoutePath;
import campusguider.core.model.Area;
import campusguider.core.model.Bounds;
import campusguider.core.model.Building;
import campusguider.core.model.CampusWorld;
import campusguider.core.model.Gate;
import campusguider.core.model.Poi;
import campusguider.core.model.Road;
import campusguider.core.model.Shapes;
import campusguider.core.model.Vec2;
import campusguider.core.realtime.BuildingStatus;
import campusguider.core.realtime.RealtimeSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 平面建模实现（流程图“建模函数”的默认实现）。
 * 输出与渲染无关的 SceneModel：图元自带 baseZ / height，未来立体建模可直接读取这些高度字段做挤出。
 */
public final class FlatModelBuilder implements ModelBuilder {

    private static final double L_BORDER = 1;
    private static final double L_AREA = 10;
    private static final double L_AREA_LABEL = 12;
    private static final double L_ROAD_CASING = 20;
    private static final double L_ROAD = 21;
    private static final double L_ROUTE_GLOW = 30;
    private static final double L_ROUTE = 32;
    private static final double L_SHADOW = 38;
    private static final double L_BUILDING = 40;
    private static final double L_GATE = 45;
    private static final double L_POI = 46;
    private static final double L_LABEL = 50;
    private static final double L_ROUTE_MARKER = 60;

    @Override
    public String modeName() {
        return "平面建模（Flat 2D）";
    }

    @Override
    public SceneModel build(SceneBuildRequest request) {
        CampusWorld w = request.world();
        RealtimeSnapshot snapshot = request.snapshot();
        SceneModel.Builder scene = SceneModel.builder(w.id())
                .size(w.width(), w.height())
                .background(color(w, "terrain", "#E9F0E4"));

        addBorder(scene, w);
        addAreas(scene, w);
        addRoads(scene, w);
        addRoute(scene, w, request.route());
        addBuildings(scene, w, snapshot, request);
        addGates(scene, w);
        addPois(scene, w);
        addBuildingLabels(scene, w, snapshot, request);
        addRouteMarkers(scene, w, request);

        for (SceneHook hook : request.hooks()) {
            hook.apply(request, scene);
        }
        addLegend(scene, w);

        if (request.route() != null && request.route().points().size() >= 2) {
            scene.focusBounds(Bounds.ofPoints(request.route().points()).inflate(60));
        }
        return scene.build();
    }

    private void addBorder(SceneModel.Builder scene, CampusWorld w) {
        scene.add(new PolygonPrimitive("world-border", Shapes.rect(4, 4, w.width() - 8, w.height() - 8),
                0, 0, null, color(w, "border", "#2F4A36"), 2.2f, 1f, L_BORDER));
    }

    private void addAreas(SceneModel.Builder scene, CampusWorld w) {
        for (Area area : w.areas()) {
            String fillKey = switch (area.type()) {
                case GREEN -> "green";
                case PLAZA -> "plaza";
                case WATER -> "water";
                case SPORTS -> "activity";
            };
            String fill = color(w, fillKey, "#BCD8B2");
            String stroke = color(w, "areaStroke", "#93B287");
            scene.add(new PolygonPrimitive("area-" + area.id(), area.polygon(), 0, 0,
                    fill, stroke, 1.2f, 0.95f, L_AREA));
            if (area.label() != null && !area.label().isBlank()) {
                Vec2 lp = area.labelPos() != null ? area.labelPos() : Shapes.centroid(area.polygon());
                scene.add(new LabelPrimitive(area.label(), lp, color(w, "labelMuted", "#3F6B4A"),
                        13f, true, true, LabelPrimitive.Align.CENTER, L_AREA_LABEL));
            }
        }
    }

    private void addRoads(SceneModel.Builder scene, CampusWorld w) {
        String casing = color(w, "roadCasing", "#C3C7C2");
        String roadFill = color(w, "road", "#FBFBF8");
        String mainFill = color(w, "roadMain", "#FFFFFF");
        for (Road road : w.roads()) {
            double width = road.width() + (road.main() ? 5 : 3);
            scene.add(new LinePrimitive("casing-" + road.id(), road.points(), width, casing, 1f,
                    LinePrimitive.Style.SOLID, L_ROAD_CASING));
        }
        for (Road road : w.roads()) {
            scene.add(new LinePrimitive("road-" + road.id(), road.points(), road.width(),
                    road.main() ? mainFill : roadFill, 1f, LinePrimitive.Style.SOLID, L_ROAD));
        }
    }

    private void addRoute(SceneModel.Builder scene, CampusWorld w, RoutePath route) {
        if (route == null || route.points().size() < 2) {
            return;
        }
        String routeColor = color(w, "route", "#E8590C");
        scene.add(new LinePrimitive("route-glow", route.points(), 26, routeColor, 0.28f,
                LinePrimitive.Style.SOLID, L_ROUTE_GLOW));
        scene.add(new LinePrimitive("route-core", route.points(), 8, routeColor, 1f,
                LinePrimitive.Style.SOLID, L_ROUTE));
    }

    private void addBuildings(SceneModel.Builder scene, CampusWorld w, RealtimeSnapshot snapshot,
                              SceneBuildRequest request) {
        String stroke = color(w, "buildingStroke", "#4B5563");
        String closedFill = color(w, "statusClosed", "#D5DADF");
        String routeColor = color(w, "route", "#E8590C");
        int index = 0;
        for (Building b : w.buildings()) {
            boolean isStart = request.start() != null && request.start().id().equals(b.id());
            boolean isEnd = request.end() != null && request.end().id().equals(b.id());
            boolean closed = snapshot != null && !snapshot.statusOf(b.id()).open() && !isStart && !isEnd;

            // 依据建筑高度计算伪 3D 投影阴影，平面阶段也能体现体量差异
            double shadowDx = Math.min(9, 1.5 + b.heightMeters() * 0.12);
            double shadowDy = Math.min(10, 2.0 + b.heightMeters() * 0.15);
            List<Vec2> shadow = new ArrayList<>(b.footprint().size());
            for (Vec2 p : b.footprint()) {
                shadow.add(new Vec2(p.x() + shadowDx, p.y() + shadowDy));
            }
            scene.add(new PolygonPrimitive("shadow-" + b.id(), shadow, 0, 0, "#1F2933", null,
                    0f, 0.13f, L_SHADOW + index * 0.001));

            String fill = closed ? closedFill : color(w, b.category().paletteKey(), "#D9DEE3");
            float strokeWidth = (isStart || isEnd) ? 3.0f : 1.4f;
            String strokeColor = (isStart || isEnd) ? routeColor : stroke;
            scene.add(new PolygonPrimitive("building-" + b.id(), b.footprint(), 0, b.heightMeters(),
                    fill, strokeColor, strokeWidth, 1f, L_BUILDING + index * 0.001));
            index++;
        }
    }

    private void addGates(SceneModel.Builder scene, CampusWorld w) {
        String fill = color(w, "gate", "#5B4636");
        for (Gate gate : w.gates()) {
            List<Vec2> marker = Shapes.rect(gate.pos().x() - 12, gate.pos().y() - 8, 24, 16);
            scene.add(new PolygonPrimitive("gate-" + gate.id(), marker, 0, 8.5, fill, "#FFFFFF",
                    2f, 1f, L_GATE));
            scene.add(new LabelPrimitive(gate.name(), new Vec2(gate.pos().x(), gate.pos().y() + 22),
                    fill, 12f, true, true, LabelPrimitive.Align.CENTER, L_GATE + 0.1));
        }
    }

    private void addPois(SceneModel.Builder scene, CampusWorld w) {
        String fill = color(w, "landmark", "#D62828");
        for (Poi poi : w.pois()) {
            scene.add(new PolygonPrimitive("poi-" + poi.id(), Shapes.ellipse(poi.pos().x(), poi.pos().y(), 11, 11),
                    0, 6, fill, "#FFFFFF", 2f, 1f, L_POI));
            scene.add(new LabelPrimitive(poi.name(), new Vec2(poi.pos().x(), poi.pos().y() + 24),
                    color(w, "label", "#1F2933"), 11.5f, true, true, LabelPrimitive.Align.CENTER, L_POI + 0.1));
        }
    }

    private void addBuildingLabels(SceneModel.Builder scene, CampusWorld w, RealtimeSnapshot snapshot,
                                   SceneBuildRequest request) {
        String labelColor = color(w, "label", "#1F2933");
        String mutedColor = color(w, "labelMuted", "#6B7280");
        int index = 0;
        for (Building b : w.buildings()) {
            Bounds bb = b.bounds();
            boolean isStart = request.start() != null && request.start().id().equals(b.id());
            boolean isEnd = request.end() != null && request.end().id().equals(b.id());
            float fontSize = bb.width() < 52 ? 9.2f : bb.width() > 110 ? 12.0f : 10.4f;
            if (bb.height() < 26) {
                fontSize = Math.min(fontSize, 9.0f);
            }
            double availableWidth = bb.width() * 0.92;
            // 优先轻微缩小字号保持单行；仍放不下再按语义换行
            while (textWidth(b.name(), fontSize) > availableWidth && fontSize > 8.6f) {
                fontSize -= 0.6f;
            }
            BuildingStatus status = snapshot == null ? null : snapshot.statusOf(b.id());
            boolean closed = status != null && !status.open() && !isStart && !isEnd;
            String text = wrapName(b.name(), availableWidth, fontSize);
            // 起点建筑标签下移、终点建筑标签上移，避开中心的标记点与“起点/终点”文字
            double labelOffsetY = isEnd ? -20 : isStart ? 20 : 0;
            Vec2 center = b.center();
            Vec2 labelPos = new Vec2(center.x(), center.y() + labelOffsetY);
            scene.add(new LabelPrimitive(text, labelPos, closed ? mutedColor : labelColor,
                    fontSize, true, true, LabelPrimitive.Align.CENTER, L_LABEL + index * 0.001));
            index++;
        }
    }

    private void addRouteMarkers(SceneModel.Builder scene, CampusWorld w, SceneBuildRequest request) {
        if (request.start() == null && request.end() == null) {
            return;
        }
        if (request.start() != null) {
            addMarker(scene, "start", request.start().center(), color(w, "startMarker", "#16A34A"),
                    "起点", -24, w);
        }
        if (request.end() != null) {
            addMarker(scene, "end", request.end().center(), color(w, "endMarker", "#DC2626"),
                    "终点", 26, w);
        }
    }

    private void addMarker(SceneModel.Builder scene, String id, Vec2 pos, String color, String label,
                           double labelOffsetY, CampusWorld w) {
        scene.add(new PolygonPrimitive("marker-" + id + "-ring", Shapes.ellipse(pos.x(), pos.y(), 16, 16),
                0, 5, color, color, 2f, 0.22f, L_ROUTE_MARKER));
        scene.add(new PolygonPrimitive("marker-" + id + "-dot", Shapes.ellipse(pos.x(), pos.y(), 6.5, 6.5),
                0, 5, color, "#FFFFFF", 1.8f, 1f, L_ROUTE_MARKER + 0.1));
        scene.add(new LabelPrimitive(label, new Vec2(pos.x(), pos.y() + labelOffsetY), color,
                12f, true, true, LabelPrimitive.Align.CENTER, L_ROUTE_MARKER + 0.2));
    }

    private void addLegend(SceneModel.Builder scene, CampusWorld w) {
        String stroke = color(w, "buildingStroke", "#4B5563");
        Building.Category[] order = {
                Building.Category.APARTMENT, Building.Category.ACTIVITY, Building.Category.DINING,
                Building.Category.TEACHING, Building.Category.SPORTS, Building.Category.SERVICE
        };
        Map<String, String> labels = Map.of(
                "apartment", "公寓", "activity", "活动场地", "dining", "餐厅",
                "teaching", "教学建筑", "sports", "体育场馆", "service", "服务设施");
        for (Building.Category c : order) {
            String key = c.paletteKey();
            scene.legend(new SceneModel.LegendEntry(labels.getOrDefault(key, c.label()),
                    color(w, key, "#D9DEE3"), stroke));
        }
        scene.legend(new SceneModel.LegendEntry("植被", color(w, "green", "#BCD8B2"),
                color(w, "areaStroke", "#93B287")));
        scene.legend(new SceneModel.LegendEntry("导航路线", color(w, "route", "#E8590C"), null));
    }

    private String wrapName(String name, double availableWidth, float fontSize) {
        if (name.contains("\n") || name.length() <= 2 || textWidth(name, fontSize) <= availableWidth) {
            return name;
        }
        int paren = name.indexOf('（');
        if (paren > 0) {
            return name.substring(0, paren) + "\n" + name.substring(paren);
        }
        int activity = name.indexOf("活动中心");
        if (activity > 0) {
            return name.substring(0, activity) + "\n" + name.substring(activity);
        }
        if (name.contains("号公寓") && name.length() >= 5) {
            int pos = name.indexOf("号公寓");
            return name.substring(0, pos + 1) + "\n" + name.substring(pos + 1);
        }
        int mid = (name.length() + 1) / 2;
        return name.substring(0, mid) + "\n" + name.substring(mid);
    }

    private double textWidth(String text, float fontSize) {
        double width = 0;
        for (int i = 0; i < text.length(); i++) {
            width += fontSize * (text.charAt(i) < 128 ? 0.6 : 1.0);
        }
        return width;
    }

    private String color(CampusWorld w, String key, String fallback) {
        String c = w.color(key, fallback);
        return c == null || c.isBlank() ? fallback : c;
    }
}
