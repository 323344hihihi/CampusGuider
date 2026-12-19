package campusguider;

import campusguider.core.data.CampusPack;
import campusguider.core.data.CampusPackRegistry;
import campusguider.core.graph.DijkstraRouter;
import campusguider.core.graph.RoadGraph;
import campusguider.core.mod.ModRegistry;
import campusguider.core.mod.builtin.DemoTimelineMod;
import campusguider.core.modeling.FlatModelBuilder;
import campusguider.core.modeling.ModelingFunctions;
import campusguider.core.modeling.SceneBuildRequest;
import campusguider.core.modeling.SceneModel;
import campusguider.core.nav.BuildingFunctions;
import campusguider.core.nav.NavigationResult;
import campusguider.core.nav.NavigationService;
import campusguider.core.nav.RoadFunctions;
import campusguider.core.realtime.PeopleProvider;
import campusguider.core.realtime.RealtimeProvider;
import campusguider.core.realtime.RealtimeService;
import campusguider.core.realtime.RealtimeSnapshot;
import campusguider.core.realtime.ScheduledPeopleProvider;
import campusguider.core.realtime.TimeBasedBuildingProvider;
import campusguider.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.time.Clock;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 程序入口。
 * 默认启动图形界面；传入 --check 时执行无界面自检（用于自动化验证导航与建模链路）。
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        String packId = null;
        boolean checkMode = false;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--check" -> checkMode = true;
                case "--pack" -> {
                    if (i + 1 < args.length) {
                        packId = args[++i];
                    }
                }
                default -> {
                }
            }
        }
        try {
            CampusPackRegistry registry = new CampusPackRegistry();
            CampusPack pack = packId == null ? registry.loadDefault() : registry.load(packId);

            ModRegistry mods = new ModRegistry();
            mods.install(new DemoTimelineMod());

            List<RealtimeProvider> realtimeProviders = new ArrayList<>();
            realtimeProviders.add(new TimeBasedBuildingProvider());
            realtimeProviders.addAll(pack.realtimeProviders());
            realtimeProviders.addAll(mods.realtimeProviders());
            List<PeopleProvider> peopleProviders = new ArrayList<>();
            peopleProviders.add(new ScheduledPeopleProvider());
            peopleProviders.addAll(pack.peopleProviders());
            peopleProviders.addAll(mods.peopleProviders());
            RealtimeService realtime = new RealtimeService(pack.world(), realtimeProviders, peopleProviders,
                    Clock.systemDefaultZone());

            BuildingFunctions buildingFunctions = new BuildingFunctions(pack.world());
            RoadFunctions roadFunctions = new RoadFunctions(pack.world(), new DijkstraRouter());
            NavigationService navigation = new NavigationService(pack.world(), buildingFunctions, roadFunctions, realtime);
            ModelingFunctions modeling = ModelingFunctions.withFlatDefault();

            if (checkMode) {
                boolean ok = runCheck(pack, navigation, modeling, mods);
                if (!ok) {
                    System.exit(1);
                }
                return;
            }

            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // 保持默认外观
                }
                MainFrame frame = new MainFrame(pack, navigation, modeling, mods);
                frame.setVisible(true);
                SwingUtilities.invokeLater(frame::navigate);
            });
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static boolean runCheck(CampusPack pack, NavigationService navigation, ModelingFunctions modeling,
                                    ModRegistry mods) {
        boolean allOk = true;
        System.out.println("== CampusGuider 自检 ==");
        System.out.println("数据包: " + pack.id() + " / " + pack.displayName());
        System.out.println("建筑数: " + pack.world().buildings().size()
                + ", 道路数: " + pack.world().roads().size()
                + ", 区域数: " + pack.world().areas().size()
                + ", 校门数: " + pack.world().gates().size()
                + ", 地标数: " + pack.world().pois().size());

        RoadGraph graph = navigation.roads().graph();
        System.out.println("道路图: 节点 " + graph.nodes().size() + ", 边 " + graph.edges().size());
        boolean connected = isConnected(graph);
        System.out.println("道路网络连通性: " + (connected ? "连通" : "存在孤立节点"));
        allOk &= connected;

        RealtimeSnapshot snapshot = navigation.snapshot();
        System.out.println("实时快照: " + snapshot.formattedTime() + ", 在校人数约 " + snapshot.totalPeople()
                + ", 通知 " + snapshot.notices().size() + " 条");

        String[][] cases = {
                {"10号公寓", "新图书馆"},
                {"工科楼A座", "玉兰苑"},
                {"基础楼", "唐岛湾"},
                {"研1", "校医院"},
                {"图书馆", "图书馆"},
                {"不存在的地方", "图书馆"},
                {"图书馆", "不存在的地方"}
        };
        for (String[] c : cases) {
            NavigationResult r = navigation.navigate(c[0], c[1]);
            System.out.println("- " + c[0] + " -> " + c[1] + ": " + (r.ok() ? "OK" : "FAIL")
                    + " | " + r.message()
                    + (r.ok() ? " | 路径点数 " + r.route().points().size() + " | 道路 " + r.route().roadIds() : ""));
            if (r.ok()) {
                SceneBuildRequest request = SceneBuildRequest.withRoute(pack.world(), r.route(), r.start(), r.end(),
                        r.snapshot(), mods.sceneHooks());
                SceneModel scene = modeling.build(request);
                int polygons = 0, lines = 0, labels = 0;
                for (var p : scene.primitives()) {
                    if (p instanceof campusguider.core.modeling.PolygonPrimitive) {
                        polygons++;
                    } else if (p instanceof campusguider.core.modeling.LinePrimitive) {
                        lines++;
                    } else if (p instanceof campusguider.core.modeling.LabelPrimitive) {
                        labels++;
                    }
                }
                System.out.println("  场景模型[" + modeling.builder().modeName() + "]: 多边形 " + polygons
                        + ", 线 " + lines + ", 文字 " + labels + ", 总计 " + scene.primitives().size());
                allOk &= polygons > 0 && lines > 0 && labels > 0;
                if (c[0].equals(c[1])) {
                    allOk &= r.route().length() == 0 && polygons > 0;
                } else {
                    allOk &= r.meters() > 0 && !r.route().roadIds().isEmpty();
                }
            } else {
                allOk &= c[0].startsWith("不存在") || c[1].startsWith("不存在");
            }
        }

        System.out.println("模组: " + mods.mods().size() + " 个, 运动预设 " + mods.motionPresets().size()
                + " 个, 时间线剧本 " + mods.timelineScripts().size() + " 个, 场景钩子 " + mods.sceneHooks().size() + " 个");
        allOk &= mods.timelineScripts().size() > 0 && mods.motionPresets().size() > 0;

        SceneModel baseScene = modeling.build(SceneBuildRequest.of(pack.world(), snapshot));
        SceneModel flatScene = new FlatModelBuilder().build(SceneBuildRequest.of(pack.world(), snapshot));
        allOk &= baseScene.primitives().size() == flatScene.primitives().size();
        System.out.println("基准场景(无路线): 图元 " + baseScene.primitives().size() + ", 图例 " + baseScene.legend().size());

        System.out.println(allOk ? "ALL CHECKS PASSED" : "CHECKS FAILED");
        return allOk;
    }

    private static boolean isConnected(RoadGraph graph) {
        if (graph.nodes().isEmpty()) {
            return false;
        }
        Set<String> visited = new HashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        String start = graph.nodes().get(0).id();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty()) {
            String cur = queue.poll();
            for (RoadGraph.Edge e : graph.edgesOf(cur)) {
                if (visited.add(e.to())) {
                    queue.add(e.to());
                }
            }
        }
        if (visited.size() != graph.nodes().size()) {
            System.out.println("  孤立节点: " + (graph.nodes().size() - visited.size()));
            for (RoadGraph.Node n : graph.nodes()) {
                if (!visited.contains(n.id())) {
                    System.out.println("    " + n.id() + " @ " + n.pos());
                }
            }
        }
        return visited.size() == graph.nodes().size();
    }
}
