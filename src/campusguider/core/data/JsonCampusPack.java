package campusguider.core.data;

import campusguider.core.model.CampusWorld;

/** 由 JSON 数据包加载得到的校园包。 */
public final class JsonCampusPack implements CampusPack {

    private final CampusWorld world;

    public JsonCampusPack(CampusWorld world) {
        this.world = world;
    }

    @Override
    public String id() {
        return world.id();
    }

    @Override
    public String displayName() {
        return world.displayName();
    }

    @Override
    public CampusWorld world() {
        return world;
    }
}
