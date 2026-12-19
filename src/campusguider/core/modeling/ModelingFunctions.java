package campusguider.core.modeling;

/** 建模函数门面：面向主流程暴露统一构建入口，内部可切换平面 / 立体等建模实现。 */
public final class ModelingFunctions {

    private ModelBuilder builder;

    public ModelingFunctions(ModelBuilder builder) {
        this.builder = builder;
    }

    public static ModelingFunctions withFlatDefault() {
        return new ModelingFunctions(new FlatModelBuilder());
    }

    public SceneModel build(SceneBuildRequest request) {
        return builder.build(request);
    }

    public ModelBuilder builder() {
        return builder;
    }

    public void setBuilder(ModelBuilder builder) {
        this.builder = builder;
    }
}
