package campusguider.core.model;

import java.util.List;
import java.util.Locale;

/**
 * 建筑实体。
 * 除平面轮廓外，预留了 heightMeters / floors 字段，供后续立体（3D 挤出）建模使用。
 */
public final class Building {

    public enum Category {
        TEACHING("教学建筑", "teaching"),
        APARTMENT("公寓", "apartment"),
        DINING("餐厅", "dining"),
        ACTIVITY("活动场地", "activity"),
        SPORTS("体育场馆", "sports"),
        SERVICE("服务设施", "service"),
        OTHER("其他", "apartment");

        private final String label;
        private final String paletteKey;

        Category(String label, String paletteKey) {
            this.label = label;
            this.paletteKey = paletteKey;
        }

        public String label() {
            return label;
        }

        public String paletteKey() {
            return paletteKey;
        }
    }

    private final String id;
    private final String name;
    private final List<String> aliases;
    private final Category category;
    private final List<Vec2> footprint;
    private final double heightMeters;
    private final int floors;
    private final String description;

    public Building(String id, String name, List<String> aliases, Category category,
                    List<Vec2> footprint, double heightMeters, int floors, String description) {
        this.id = id;
        this.name = name;
        this.aliases = aliases == null ? List.of() : List.copyOf(aliases);
        this.category = category;
        this.footprint = List.copyOf(footprint);
        this.heightMeters = heightMeters;
        this.floors = floors;
        this.description = description == null ? "" : description;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public List<String> aliases() {
        return aliases;
    }

    public Category category() {
        return category;
    }

    public List<Vec2> footprint() {
        return footprint;
    }

    public double heightMeters() {
        return heightMeters;
    }

    public int floors() {
        return floors;
    }

    public String description() {
        return description;
    }

    public Vec2 center() {
        return Shapes.centroid(footprint);
    }

    public Bounds bounds() {
        return Bounds.ofPoints(footprint);
    }

    /** 名称或别名模糊匹配（忽略大小写）。 */
    public boolean matches(String query) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            return false;
        }
        if (name.toLowerCase(Locale.ROOT).contains(q)) {
            return true;
        }
        for (String alias : aliases) {
            if (alias.toLowerCase(Locale.ROOT).contains(q)) {
                return true;
            }
        }
        return false;
    }
}
