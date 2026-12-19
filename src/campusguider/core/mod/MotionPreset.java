package campusguider.core.mod;

import campusguider.core.model.Vec2;

/**
 * 预封装运动组件（类似 MC 中“写好的方块”）。
 * 未来“人物 / 事件模组”中的实体可直接复用或组合本接口的实现来获得运动行为。
 */
public interface MotionPreset {

    String id();

    String displayName();

    default String description() {
        return "";
    }

    /**
     * 计算下一帧位置。
     *
     * @param current        当前平面位置
     * @param dtSeconds      时间步长（秒）
     * @param elapsedSeconds 实体存活/运动累计时间（秒），可用于往返、巡逻等周期运动
     * @return 新的平面位置
     */
    Vec2 nextPosition(Vec2 current, double dtSeconds, double elapsedSeconds);
}
