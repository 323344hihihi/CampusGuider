package campusguider.core.mod.builtin;

import campusguider.core.mod.CampusMod;
import campusguider.core.mod.ModContext;
import campusguider.core.mod.MotionPreset;
import campusguider.core.mod.TimelineScript;
import campusguider.core.model.Vec2;

import java.util.List;

/**
 * 示例模组：演示如何通过扩展点注入“预封装运动”与“时间线剧本”。
 * 当前仅注册数据，不改动基础导航流程；后续剧本播放器、人物渲染可直接消费这些注册项。
 */
public final class DemoTimelineMod implements CampusMod {

    @Override
    public String id() {
        return "builtin.demo-timeline";
    }

    @Override
    public String displayName() {
        return "校园时间线示例";
    }

    @Override
    public String version() {
        return "0.1";
    }

    @Override
    public String description() {
        return "演示运动预设与时间线剧本扩展点（迎新日示例）";
    }

    @Override
    public String schoolId() {
        return "upc-tangguwan";
    }

    @Override
    public void apply(ModContext ctx) {
        // 预封装运动：往返巡逻（例如校园接驳车、巡逻人员）
        ctx.registerMotionPreset(new MotionPreset() {
            @Override
            public String id() {
                return "patrol.linear-shuttle";
            }

            @Override
            public String displayName() {
                return "两点往返巡逻";
            }

            @Override
            public String description() {
                return "沿起点到终点直线往返，速度 1.2 世界单位/秒";
            }

            @Override
            public Vec2 nextPosition(Vec2 current, double dtSeconds, double elapsedSeconds) {
                // 占位实现：真实项目中会持有起终点与路径；此处演示接口可被替换/组合
                return current;
            }
        });

        // 时间线剧本：开学迎新日
        ctx.registerTimelineScript(new TimelineScript.Basic(
                "upc.freshman-day",
                "迎新日校园时间线",
                8 * 3600,
                List.of(
                        new TimelineScript.Event(0, "show_notice", "", "08:00 各校门迎新点就位"),
                        new TimelineScript.Event(3600, "spawn_actor", "gate_north", "迎新志愿者"),
                        new TimelineScript.Event(3 * 3600 + 1800, "move_actor", "canteen_huicui", "午餐时段人流迁移"),
                        new TimelineScript.Event(6 * 3600, "trigger_scene", "sun_landmark", "社团招新快闪"),
                        new TimelineScript.Event(7 * 3600 + 1800, "show_notice", "", "19:30 迎新晚会（大学生活动中心）")
                )
        ));
    }
}
