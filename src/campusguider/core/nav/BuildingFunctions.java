package campusguider.core.nav;

import campusguider.core.model.Building;
import campusguider.core.model.CampusWorld;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 建筑函数（流程图节点）：负责按名称/别名搜索与定位建筑，是所有导航请求的入口数据。
 */
public final class BuildingFunctions {

    private final CampusWorld world;

    public BuildingFunctions(CampusWorld world) {
        this.world = world;
    }

    public CampusWorld world() {
        return world;
    }

    public Optional<Building> find(String query) {
        return world.findBuildingByName(query);
    }

    public Optional<Building> byId(String id) {
        return world.findBuildingById(id);
    }

    public List<Building> search(String query) {
        return world.searchBuildings(query);
    }

    public List<String> allNames() {
        List<String> names = new ArrayList<>(world.buildings().size());
        for (Building b : world.buildings()) {
            names.add(b.name());
        }
        return names;
    }
}
