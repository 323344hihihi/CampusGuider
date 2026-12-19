package campusguider.core.model;

/** 兴趣点 / 地标（不参与导航计算，可作为集合点或未来事件触发点）。 */
public record Poi(String id, String name, Vec2 pos, Category category, String description) {

    public enum Category {
        LANDMARK, SERVICE, EVENT
    }
}
