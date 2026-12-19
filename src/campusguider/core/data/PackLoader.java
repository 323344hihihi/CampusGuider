package campusguider.core.data;

import campusguider.core.model.Area;
import campusguider.core.model.Building;
import campusguider.core.model.CampusWorld;
import campusguider.core.model.Gate;
import campusguider.core.model.Poi;
import campusguider.core.model.Road;
import campusguider.core.model.Shapes;
import campusguider.core.model.Vec2;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据包加载器：把 pack.json 解析为 CampusWorld。
 * 所有静态校园内容都在数据文件中定义，修改地图 / 新增学校无需改动 Java 代码。
 */
public final class PackLoader {

    private PackLoader() {
    }

    public static CampusPack load(Path packFile) throws IOException {
        String text = Files.readString(packFile, StandardCharsets.UTF_8);
        return parse(text);
    }

    public static CampusPack loadFromClasspath(String resourcePath) throws IOException {
        try (InputStream in = PackLoader.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("类路径中找不到数据包: " + resourcePath);
            }
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @SuppressWarnings("unchecked")
    public static CampusPack parse(String json) {
        Map<String, Object> root = (Map<String, Object>) MiniJson.parse(json);
        String id = str(root, "id", "unnamed-campus");
        String name = str(root, "name", id);
        double width = num(root, "width", 1000);
        double height = num(root, "height", 600);
        double metersPerUnit = num(root, "metersPerUnit", 1.0);

        Map<String, String> palette = new LinkedHashMap<>();
        Object paletteObj = root.get("palette");
        if (paletteObj instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> e : map.entrySet()) {
                palette.put(String.valueOf(e.getKey()), String.valueOf(e.getValue()));
            }
        }

        List<Area> areas = new ArrayList<>();
        for (Object o : list(root.get("areas"))) {
            Map<String, Object> m = (Map<String, Object>) o;
            areas.add(new Area(
                    str(m, "id", "area" + areas.size()),
                    str(m, "name", ""),
                    areaType(str(m, "type", "GREEN")),
                    points(m.get("polygon")),
                    m.containsKey("label") ? str(m, "label", null) : null,
                    m.containsKey("labelPos") ? point(m.get("labelPos")) : null));
        }

        List<Road> roads = new ArrayList<>();
        for (Object o : list(root.get("roads"))) {
            Map<String, Object> m = (Map<String, Object>) o;
            roads.add(new Road(
                    str(m, "id", "road" + roads.size()),
                    points(m.get("points")),
                    num(m, "width", 10),
                    bool(m, "main", false)));
        }

        List<Building> buildings = new ArrayList<>();
        for (Object o : list(root.get("buildings"))) {
            Map<String, Object> m = (Map<String, Object>) o;
            List<String> aliases = new ArrayList<>();
            for (Object a : list(m.get("aliases"))) {
                aliases.add(String.valueOf(a));
            }
            buildings.add(new Building(
                    str(m, "id", "b" + buildings.size()),
                    str(m, "name", "未命名建筑"),
                    aliases,
                    category(str(m, "category", "OTHER")),
                    parseShape(m.get("shape")),
                    num(m, "height", 12),
                    (int) num(m, "floors", 1),
                    str(m, "description", "")));
        }

        List<Gate> gates = new ArrayList<>();
        for (Object o : list(root.get("gates"))) {
            Map<String, Object> m = (Map<String, Object>) o;
            gates.add(new Gate(
                    str(m, "id", "gate" + gates.size()),
                    str(m, "name", "校门"),
                    point(m.get("pos")),
                    str(m, "side", "")));
        }

        List<Poi> pois = new ArrayList<>();
        for (Object o : list(root.get("pois"))) {
            Map<String, Object> m = (Map<String, Object>) o;
            pois.add(new Poi(
                    str(m, "id", "poi" + pois.size()),
                    str(m, "name", "地标"),
                    point(m.get("pos")),
                    poiCategory(str(m, "category", "LANDMARK")),
                    str(m, "description", "")));
        }

        CampusWorld world = new CampusWorld(id, name, width, height, metersPerUnit, palette,
                buildings, roads, areas, gates, pois);
        return new JsonCampusPack(world);
    }

    @SuppressWarnings("unchecked")
    private static List<Vec2> parseShape(Object shapeObj) {
        if (!(shapeObj instanceof Map<?, ?>)) {
            throw new IllegalArgumentException("建筑缺少 shape 字段");
        }
        Map<String, Object> shape = (Map<String, Object>) shapeObj;
        String type = str(shape, "type", "rect");
        return switch (type) {
            case "rect" -> Shapes.rect(num(shape, "x", 0), num(shape, "y", 0),
                    num(shape, "w", 10), num(shape, "h", 10));
            case "ellipse", "circle" -> Shapes.ellipse(num(shape, "cx", 0), num(shape, "cy", 0),
                    num(shape, "rx", num(shape, "r", 10)), num(shape, "ry", num(shape, "r", 10)));
            case "arc" -> Shapes.arc(num(shape, "cx", 0), num(shape, "cy", 0),
                    num(shape, "inner", 10), num(shape, "outer", 20),
                    num(shape, "startDeg", 0), num(shape, "endDeg", 180));
            case "polygon" -> points(shape.get("points"));
            default -> throw new IllegalArgumentException("未知的 shape 类型: " + type);
        };
    }

    private static Area.Type areaType(String s) {
        try {
            return Area.Type.valueOf(s.trim().toUpperCase());
        } catch (Exception e) {
            return Area.Type.GREEN;
        }
    }

    private static Building.Category category(String s) {
        try {
            return Building.Category.valueOf(s.trim().toUpperCase());
        } catch (Exception e) {
            return Building.Category.OTHER;
        }
    }

    private static Poi.Category poiCategory(String s) {
        try {
            return Poi.Category.valueOf(s.trim().toUpperCase());
        } catch (Exception e) {
            return Poi.Category.LANDMARK;
        }
    }

    private static List<Vec2> points(Object obj) {
        List<Vec2> pts = new ArrayList<>();
        for (Object o : list(obj)) {
            pts.add(point(o));
        }
        return pts;
    }

    private static Vec2 point(Object obj) {
        if (obj instanceof List<?> l && l.size() >= 2) {
            return new Vec2(((Number) l.get(0)).doubleValue(), ((Number) l.get(1)).doubleValue());
        }
        throw new IllegalArgumentException("坐标点格式应为 [x, y]");
    }

    private static List<?> list(Object obj) {
        return obj instanceof List<?> l ? l : List.of();
    }

    private static String str(Map<String, Object> map, String key, String fallback) {
        Object v = map.get(key);
        return v == null ? fallback : String.valueOf(v);
    }

    private static double num(Map<String, Object> map, String key, double fallback) {
        Object v = map.get(key);
        return v instanceof Number n ? n.doubleValue() : fallback;
    }

    private static boolean bool(Map<String, Object> map, String key, boolean fallback) {
        Object v = map.get(key);
        return v instanceof Boolean b ? b : fallback;
    }
}
