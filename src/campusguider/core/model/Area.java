package campusguider.core.model;

import java.util.List;

/** 非建筑面状要素：绿地、广场、水域等，可带文字标注。 */
public record Area(String id, String name, Type type, List<Vec2> polygon, String label, Vec2 labelPos) {

    public enum Type {
        GREEN, PLAZA, WATER, SPORTS
    }

    public Area {
        polygon = List.copyOf(polygon);
    }
}
