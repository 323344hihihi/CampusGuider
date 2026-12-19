package campusguider.core.mod;

import campusguider.core.modeling.SceneHook;
import campusguider.core.realtime.PeopleProvider;
import campusguider.core.realtime.RealtimeProvider;

/** Mod 注册上下文：暴露系统预留的全部扩展点。 */
public interface ModContext {

    void registerRealtimeProvider(RealtimeProvider provider);

    void registerPeopleProvider(PeopleProvider provider);

    void registerMotionPreset(MotionPreset preset);

    void registerTimelineScript(TimelineScript script);

    /** 场景构建钩子：可在建模阶段追加人物、事件、特效等图元（为时间线/剧本渲染预留）。 */
    void registerSceneHook(SceneHook hook);
}
