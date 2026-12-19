package campusguider.core.graph;

import campusguider.core.model.Road;
import campusguider.core.model.Vec2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 道路图：由 CampusWorld 中的道路折线自动构建。
 * 约定：道路之间的交汇点共享（或非常接近）同一坐标；接近的点会被合并为一个图节点。
 */
public final class RoadGraph {

    public record Node(String id, Vec2 pos) {
    }

    public record Edge(String roadId, String from, String to, double length) {
    }

    private final List<Node> nodes;
    private final List<Edge> edges;
    private final Map<String, List<Edge>> adjacency;
    private final double snapTolerance;

    private RoadGraph(List<Node> nodes, List<Edge> edges, Map<String, List<Edge>> adjacency, double snapTolerance) {
        this.nodes = List.copyOf(nodes);
        this.edges = List.copyOf(edges);
        this.adjacency = adjacency;
        this.snapTolerance = snapTolerance;
    }

    public static RoadGraph build(List<Road> roads) {
        return build(roads, 4.0);
    }

    public static RoadGraph build(List<Road> roads, double snapTolerance) {
        List<Node> nodes = new ArrayList<>();
        List<Edge> edges = new ArrayList<>();
        Map<String, List<Edge>> adjacency = new LinkedHashMap<>();
        int edgeSeq = 0;
        for (Road road : roads) {
            String prevNodeId = null;
            for (int i = 0; i < road.points().size(); i++) {
                Vec2 p = road.points().get(i);
                String nodeId = findOrCreate(nodes, p, snapTolerance);
                if (prevNodeId != null && !prevNodeId.equals(nodeId)) {
                    Node a = nodeById(nodes, prevNodeId);
                    Node b = nodeById(nodes, nodeId);
                    double len = a.pos().distance(b.pos());
                    Edge edge = new Edge(road.id(), prevNodeId, nodeId, len);
                    edges.add(edge);
                    adjacency.computeIfAbsent(prevNodeId, k -> new ArrayList<>()).add(edge);
                    adjacency.computeIfAbsent(nodeId, k -> new ArrayList<>()).add(
                            new Edge(road.id(), nodeId, prevNodeId, len));
                    edgeSeq++;
                } else if (prevNodeId != null) {
                    // 同一条路内连续重合点，跳过自环
                    edgeSeq++;
                }
                prevNodeId = nodeId;
            }
        }
        return new RoadGraph(nodes, edges, adjacency, snapTolerance);
    }

    private static String findOrCreate(List<Node> nodes, Vec2 p, double tolerance) {
        for (Node n : nodes) {
            if (n.pos().distance(p) <= tolerance) {
                return n.id();
            }
        }
        String id = "n" + nodes.size();
        nodes.add(new Node(id, p));
        return id;
    }

    private static Node nodeById(List<Node> nodes, String id) {
        for (Node n : nodes) {
            if (n.id().equals(id)) {
                return n;
            }
        }
        throw new IllegalStateException("节点不存在: " + id);
    }

    public List<Node> nodes() {
        return nodes;
    }

    public List<Edge> edges() {
        return edges;
    }

    public Map<String, List<Edge>> adjacency() {
        return Collections.unmodifiableMap(adjacency);
    }

    public List<Edge> edgesOf(String nodeId) {
        return adjacency.getOrDefault(nodeId, List.of());
    }

    public Optional<Node> node(String id) {
        for (Node n : nodes) {
            if (n.id().equals(id)) {
                return Optional.of(n);
            }
        }
        return Optional.empty();
    }

    public Optional<Node> nearestNode(Vec2 p) {
        Node best = null;
        double bestDist = Double.MAX_VALUE;
        for (Node n : nodes) {
            double d = n.pos().distance(p);
            if (d < bestDist) {
                bestDist = d;
                best = n;
            }
        }
        return Optional.ofNullable(best);
    }

    public double snapTolerance() {
        return snapTolerance;
    }

    public Map<String, String> roadNames() {
        Map<String, String> names = new HashMap<>();
        for (Edge e : edges) {
            names.putIfAbsent(e.roadId(), e.roadId());
        }
        return names;
    }
}
