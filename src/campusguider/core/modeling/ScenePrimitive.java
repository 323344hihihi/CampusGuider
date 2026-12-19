package campusguider.core.modeling;

/**
 * 场景图元统一接口。z() 表示绘制层级（或 3D 中的高度层级）。
 * 平面渲染器按 z 升序绘制；未来 3D 渲染器可直接复用同一份 SceneModel，并结合 baseZ / height 做挤出。
 */
public interface ScenePrimitive {

    double z();
}
