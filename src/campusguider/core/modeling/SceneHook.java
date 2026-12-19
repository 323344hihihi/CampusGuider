package campusguider.core.modeling;

/** 场景构建钩子：Mod 可在建模阶段追加自定义图元（如人物、事件标记、剧本特效）。 */
public interface SceneHook {

    String id();

    void apply(SceneBuildRequest request, SceneModel.Builder scene);
}
