package campusguider.core.graph;

import campusguider.core.model.Vec2;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;

/** 基于 Dijkstra 的最短路径实现。 */
public final class DijkstraRouter implements PathRouter {

    @Override
    public Optional<RoutePath> findPath(RoadGraph graph, Vec2 from, Vec2 to) {
        Optional<RoadGraph.Node> fromNode = graph.nearestNode(from);
        Optional<RoadGraph.Node> toNode = graph.nearestNode(to);
        if (fromNode.isEmpty() || toNode.isEmpty()) {
            return Optional.empty();
        }
        String source = fromNode.get().id();
        String target = toNode.get().id();

        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prevNode = new HashMap<>();
        Map<String, RoadGraph.Edge> prevEdge = new HashMap<>();
        PriorityQueue<Map.Entry<String, Double>> queue =
                new PriorityQueue<>(Comparator.comparingDouble(Map.Entry::getValue));
        dist.put(source, 0.0);
        queue.add(Map.entry(source, 0.0));
        Set<String> settled = new HashSet<>();

        while (!queue.isEmpty()) {
            Map.Entry<String, Double> cur = queue.poll();
            String nodeId = cur.getKey();
            if (!settled.add(nodeId)) {
                continue;
            }
            if (nodeId.equals(target)) {
                break;
            }
            for (RoadGraph.Edge edge : graph.edgesOf(nodeId)) {
                double nd = dist.get(nodeId) + edge.length();
                if (nd < dist.getOrDefault(edge.to(), Double.MAX_VALUE)) {
                    dist.put(edge.to(), nd);
                    prevNode.put(edge.to(), nodeId);
                    prevEdge.put(edge.to(), edge);
                    queue.add(Map.entry(edge.to(), nd));
                }
            }
        }
        if (!dist.containsKey(target)) {
            return Optional.empty();
        }

        // 回溯节点序列
        List<String> nodeSeq = new ArrayList<>();
        for (String cur = target; cur != null; cur = prevNode.get(cur)) {
            nodeSeq.add(cur);
            if (cur.equals(source)) {
                break;
            }
        }
        java.util.Collections.reverse(nodeSeq);

        List<Vec2> points = new ArrayList<>();
        points.add(from);
        Set<String> roadIds = new LinkedHashSet<>();
        double totalLength = 0;
        for (int i = 0; i < nodeSeq.size(); i++) {
            RoadGraph.Node n = graph.node(nodeSeq.get(i)).orElseThrow();
            points.add(n.pos());
            if (i > 0) {
                RoadGraph.Edge e = prevEdge.get(nodeSeq.get(i));
                if (e != null) {
                    roadIds.add(e.roadId());
                    totalLength += e.length();
                }
            }
        }
        points.add(to);
        totalLength += fromNode.get().pos().distance(from);
        totalLength += toNode.get().pos().distance(to);
        return Optional.of(new RoutePath(points, nodeSeq, new ArrayList<>(roadIds), totalLength));
    }
}
