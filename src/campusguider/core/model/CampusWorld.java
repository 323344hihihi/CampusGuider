package campusguider.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 校园世界模型：一所学校的静态数据集合（建筑、道路、区域、校门、地标、配色）。
 * 由数据包（CampusPack）加载；不同学校 = 不同的 CampusWorld 数据包。
 */
public final class CampusWorld {

    private final String id;
    private final String displayName;
    private final double width;
    private final double height;
    private final double metersPerUnit;
    private final Map<String, String> palette;
    private final List<Building> buildings;
    private final List<Road> roads;
    private final List<Area> areas;
    private final List<Gate> gates;
    private final List<Poi> pois;

    public CampusWorld(String id, String displayName, double width, double height, double metersPerUnit,
                       Map<String, String> palette, List<Building> buildings, List<Road> roads,
                       List<Area> areas, List<Gate> gates, List<Poi> pois) {
        this.id = id;
        this.displayName = displayName;
        this.width = width;
        this.height = height;
        this.metersPerUnit = metersPerUnit;
        this.palette = Map.copyOf(palette);
        this.buildings = List.copyOf(buildings);
        this.roads = List.copyOf(roads);
        this.areas = List.copyOf(areas);
        this.gates = List.copyOf(gates);
        this.pois = List.copyOf(pois);
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public double width() {
        return width;
    }

    public double height() {
        return height;
    }

    public double metersPerUnit() {
        return metersPerUnit;
    }

    public Map<String, String> palette() {
        return palette;
    }

    public String color(String key, String fallback) {
        return palette.getOrDefault(key, fallback);
    }

    public List<Building> buildings() {
        return buildings;
    }

    public List<Road> roads() {
        return roads;
    }

    public List<Area> areas() {
        return areas;
    }

    public List<Gate> gates() {
        return gates;
    }

    public List<Poi> pois() {
        return pois;
    }

    public List<String> buildingNames() {
        List<String> names = new ArrayList<>(buildings.size());
        for (Building b : buildings) {
            names.add(b.name());
        }
        return names;
    }

    public Optional<Building> findBuildingById(String id) {
        return buildings.stream().filter(b -> b.id().equals(id)).findFirst();
    }

    /** 按名称/别名查找，优先精确匹配，其次包含匹配。 */
    public Optional<Building> findBuildingByName(String query) {
        if (query == null || query.isBlank()) {
            return Optional.empty();
        }
        String q = query.trim();
        for (Building b : buildings) {
            if (b.name().equals(q)) {
                return Optional.of(b);
            }
        }
        for (Building b : buildings) {
            for (String alias : b.aliases()) {
                if (alias.equalsIgnoreCase(q)) {
                    return Optional.of(b);
                }
            }
        }
        for (Building b : buildings) {
            if (b.matches(q)) {
                return Optional.of(b);
            }
        }
        return Optional.empty();
    }

    public List<Building> searchBuildings(String query) {
        if (query == null || query.isBlank()) {
            return buildings;
        }
        List<Building> result = new ArrayList<>();
        for (Building b : buildings) {
            if (b.matches(query)) {
                result.add(b);
            }
        }
        return result;
    }
}
