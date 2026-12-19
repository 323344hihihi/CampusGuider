package campusguider.core.modeling;

import campusguider.core.model.Vec2;

/** 文字图元：建筑名、区域名、地标名等。fontSize 为世界单位字号，渲染时随相机缩放。 */
public record LabelPrimitive(String text, Vec2 pos, String color, float fontSize,
                             boolean bold, boolean halo, Align align, double layer) implements ScenePrimitive {

    public enum Align {
        CENTER, LEFT, RIGHT
    }

    @Override
    public double z() {
        return layer;
    }
}
