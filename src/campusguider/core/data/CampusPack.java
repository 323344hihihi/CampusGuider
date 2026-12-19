package campusguider.core.data;

import campusguider.core.mod.CampusMod;
import campusguider.core.model.CampusWorld;
import campusguider.core.realtime.PeopleProvider;
import campusguider.core.realtime.RealtimeProvider;

import java.util.List;

/**
 * 校园数据包：一所学校 = 一个数据包（对应“每个学校还要定制”）。
 * 数据包提供静态世界模型，并可附带自己的实时数据源、人员数据源与模组。
 */
public interface CampusPack {

    String id();

    String displayName();

    CampusWorld world();

    default List<RealtimeProvider> realtimeProviders() {
        return List.of();
    }

    default List<PeopleProvider> peopleProviders() {
        return List.of();
    }

    default List<CampusMod> mods() {
        return List.of();
    }
}
