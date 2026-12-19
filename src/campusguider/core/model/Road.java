package campusguider.core.model;

import java.util.List;

/** 道路：折线中心线 + 宽度，既用于绘制，也用于构建道路图网络。 */
public record Road(String id, List<Vec2> points, double width, boolean main) {

    public Road {
        points = List.copyOf(points);
    }
}
