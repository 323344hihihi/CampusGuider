package campusguider.core.mod;

/**
 * 模组扩展入口：一个学校定制包 / 玩家自制内容包都可以实现本接口，
 * 在 {@link #apply(ModContext)} 中注册实时数据源、运动预设、时间线剧本或场景钩子。
 * 对应讨论中的“热门学校提供模组”“像 MC / Roblox 一样自己搭建地图和模组”。
 */
public interface CampusMod {

    String id();

    String displayName();

    default String version() {
        return "0.1";
    }

    default String description() {
        return "";
    }

    /** 所属学校数据包 id；为空表示通用模组。 */
    default String schoolId() {
        return "";
    }

    void apply(ModContext ctx);
}
