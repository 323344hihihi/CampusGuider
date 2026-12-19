package campusguider.core.mod;

import java.util.List;

/**
 * 时间线剧本扩展点：让“地图”不止有静态模型，还能按时间轴驱动人物与事件
 * （对应讨论中“MC 地图只有模型，不能单机沉浸式体验剧本”的改进方向）。
 */
public interface TimelineScript {

    String id();

    String title();

    /** 剧本总时长（秒）。 */
    double durationSeconds();

    List<Event> events();

    /**
     * 剧本事件。
     *
     * @param atSeconds 触发时间（秒）
     * @param type      事件类型（如 spawn_actor / move_actor / show_notice / trigger_scene）
     * @param targetId  关联实体或建筑 id（可为空）
     * @param payload   附加数据（展示文本、运动预设 id 等）
     */
    record Event(double atSeconds, String type, String targetId, String payload) {
    }

    /** 轻量默认实现，便于数据包 / Mod 直接构造剧本。 */
    record Basic(String id, String title, double durationSeconds, List<Event> events) implements TimelineScript {
        public Basic {
            events = List.copyOf(events);
        }
    }
}
