package campusguider.core.modeling;

/**
 * 建模函数接口（流程图中的“建模函数”）。
 * 当前实现：FlatModelBuilder（平面建模）。
 * 后续实现：ExtrudeModelBuilder / MeshModelBuilder 等立体建模，只需实现本接口并在 ModelingFunctions 中替换。
 */
public interface ModelBuilder {

    String modeName();

    SceneModel build(SceneBuildRequest request);
}
