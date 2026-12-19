package campusguider.ui;

import campusguider.core.data.CampusPack;
import campusguider.core.model.Building;
import campusguider.core.model.CampusWorld;
import campusguider.core.mod.CampusMod;
import campusguider.core.mod.ModRegistry;
import campusguider.core.mod.MotionPreset;
import campusguider.core.mod.TimelineScript;
import campusguider.core.modeling.ModelingFunctions;
import campusguider.core.modeling.SceneBuildRequest;
import campusguider.core.modeling.SceneModel;
import campusguider.core.nav.NavigationResult;
import campusguider.core.nav.NavigationService;
import campusguider.core.realtime.BuildingStatus;
import campusguider.core.realtime.RealtimeSnapshot;
import campusguider.render.Canvas;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.util.List;

/** 主窗口：工具栏（输入起终点）+ 画布 + 信息面板 + 状态栏。 */
public final class MainFrame extends JFrame {

    private static final Color HEADER_BG = new Color(0xF8, 0xFA, 0xFC);
    private static final Color BORDER_COLOR = new Color(0xE2, 0xE8, 0xF0);
    private static final Color TEXT_DARK = new Color(0x0F, 0x17, 0x2A);
    private static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);
    private static final Color ACCENT = new Color(0xE8, 0x59, 0x0C);
    private static final Font UI_FONT = new Font("Microsoft YaHei", Font.PLAIN, 13);

    private final CampusPack pack;
    private final CampusWorld world;
    private final NavigationService nav;
    private final ModelingFunctions modeling;
    private final ModRegistry mods;

    private final Canvas canvas = new Canvas();
    private JComboBox<String> startCombo;
    private JComboBox<String> endCombo;
    private JEditorPane infoPane;
    private JLabel statusLabel;
    private boolean suppressEvents;

    public MainFrame(CampusPack pack, NavigationService nav, ModelingFunctions modeling, ModRegistry mods) {
        super("CampusGuider · " + pack.displayName());
        this.pack = pack;
        this.world = pack.world();
        this.nav = nav;
        this.modeling = modeling;
        this.mods = mods;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(1120, 720));

        add(buildToolbar(), BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(buildInfoPanel(), BorderLayout.EAST);
        add(buildStatusBar(), BorderLayout.SOUTH);

        setSize(1420, 880);
        setLocationRelativeTo(null);
    }

    private JComponent buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout(20, 0));
        bar.setBackground(HEADER_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(10, 16, 10, 16)));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("CampusGuider");
        title.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        title.setForeground(TEXT_DARK);
        JLabel subtitle = new JLabel(pack.displayName() + " · 校园导览");
        subtitle.setFont(new Font("Microsoft YaHei", Font.PLAIN, 11));
        subtitle.setForeground(TEXT_MUTED);
        brand.add(title);
        brand.add(subtitle);
        bar.add(brand, BorderLayout.WEST);

        startCombo = createBuildingCombo("10号公寓");
        endCombo = createBuildingCombo("新图书馆");

        JButton swapButton = new JButton("⇄");
        swapButton.setToolTipText("交换起点与终点");
        swapButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        swapButton.setMargin(new java.awt.Insets(2, 6, 2, 6));
        swapButton.setFocusPainted(false);
        swapButton.addActionListener(e -> {
            String s = textOf(startCombo);
            suppressEvents = true;
            startCombo.setSelectedItem(textOf(endCombo));
            endCombo.setSelectedItem(s);
            suppressEvents = false;
            navigate();
        });

        JButton navButton = new JButton("开始导航");
        navButton.setFont(UI_FONT.deriveFont(Font.BOLD));
        navButton.setForeground(Color.WHITE);
        navButton.setBackground(ACCENT);
        navButton.setOpaque(true);
        navButton.setBorderPainted(false);
        navButton.setFocusPainted(false);
        navButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        navButton.setPreferredSize(new Dimension(104, 30));
        navButton.addActionListener(e -> navigate());

        JButton focusButton = new JButton("聚焦路线");
        focusButton.setFont(UI_FONT);
        focusButton.setFocusPainted(false);
        focusButton.addActionListener(e -> canvas.fitFocus());

        JButton fitButton = new JButton("全图");
        fitButton.setFont(UI_FONT);
        fitButton.setFocusPainted(false);
        fitButton.addActionListener(e -> canvas.fitAll());

        javax.swing.JToggleButton gridButton = new javax.swing.JToggleButton("网格", true);
        gridButton.setFont(UI_FONT);
        gridButton.setFocusPainted(false);
        gridButton.setToolTipText("显示 / 隐藏对齐网格：细线 50、粗线 100 世界单位，便于手动对齐");
        gridButton.addActionListener(e -> canvas.setGridVisible(gridButton.isSelected()));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        controls.setOpaque(false);
        controls.add(styledLabel("起点"));
        controls.add(startCombo);
        controls.add(swapButton);
        controls.add(styledLabel("终点"));
        controls.add(endCombo);
        controls.add(navButton);
        controls.add(focusButton);
        controls.add(fitButton);
        controls.add(gridButton);
        bar.add(controls, BorderLayout.CENTER);
        return bar;
    }

    private JComboBox<String> createBuildingCombo(String defaultValue) {
        List<String> names = world.buildingNames();
        JComboBox<String> combo = new JComboBox<>(names.toArray(new String[0]));
        combo.setEditable(true);
        combo.setFont(UI_FONT);
        combo.setPreferredSize(new Dimension(176, 30));
        combo.setSelectedItem(defaultValue);
        combo.setToolTipText("可直接输入建筑名称或别名（支持模糊匹配），回车或点击“开始导航”");
        combo.addActionListener(e -> {
            if (!suppressEvents) {
                navigate();
            }
        });
        return combo;
    }

    private JLabel styledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UI_FONT);
        label.setForeground(new Color(0x33, 0x41, 0x55));
        return label;
    }

    private JComponent buildInfoPanel() {
        infoPane = new JEditorPane();
        infoPane.setContentType("text/html");
        infoPane.setEditable(false);
        infoPane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        infoPane.setBackground(Color.WHITE);
        infoPane.setBorder(new EmptyBorder(0, 0, 0, 0));
        infoPane.setMargin(new java.awt.Insets(10, 12, 14, 12));
        JScrollPane scroll = new JScrollPane(infoPane);
        scroll.setPreferredSize(new Dimension(348, 0));
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder()));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JComponent buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(0xF1, 0xF5, 0xF9));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(6, 14, 6, 14)));
        statusLabel = new JLabel("就绪");
        statusLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(0x33, 0x41, 0x55));
        JLabel hint = new JLabel("滚轮缩放 · 左键拖拽移动视角 · 双击复位 · 数据驱动 + 模块化");
        hint.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        hint.setForeground(TEXT_MUTED);
        hint.setHorizontalAlignment(SwingConstants.RIGHT);
        bar.add(statusLabel, BorderLayout.CENTER);
        bar.add(hint, BorderLayout.EAST);
        return bar;
    }

    private String textOf(JComboBox<String> combo) {
        Object value = combo.isEditable() ? combo.getEditor().getItem() : combo.getSelectedItem();
        return value == null ? "" : value.toString().trim();
    }

    /** 执行一次导航：调用导航服务 → 建模函数 → 画布渲染。 */
    public void navigate() {
        String startText = textOf(startCombo);
        String endText = textOf(endCombo);
        NavigationResult result = nav.navigate(startText, endText);

        SceneBuildRequest request;
        if (result.ok()) {
            request = SceneBuildRequest.withRoute(world, result.route(), result.start(), result.end(),
                    result.snapshot(), mods.sceneHooks());
        } else {
            request = new SceneBuildRequest(world, null, null, null, result.snapshot(), mods.sceneHooks());
        }
        SceneModel scene = modeling.build(request);
        canvas.setScene(scene, result.ok());
        infoPane.setText(buildInfoHtml(result));
        infoPane.setCaretPosition(0);
        if (result.ok()) {
            statusLabel.setText(result.message());
        } else {
            statusLabel.setText("导航失败：" + result.message());
        }
    }

    private String buildInfoHtml(NavigationResult result) {
        StringBuilder sb = new StringBuilder(4096);
        sb.append("<html><head><meta charset=\"UTF-8\"></head><body>");

        // 1. 导航结果
        sb.append("<div style=\"font-size:11.5pt; font-weight:bold; color:#0F172A; margin-top:12px; margin-bottom:5px;\">导航结果</div>");
        if (result.ok()) {
            sb.append("<div style=\"background-color:#F8FAFC; padding:8px; margin-bottom:6px;\"><b style=\"color:#0F172A;\">")
                    .append(esc(result.start().name())).append(" → ").append(esc(result.end().name()))
                    .append("</b><br/>").append(esc(result.message())).append("</div>");
            for (String warning : result.warnings()) {
                sb.append("<div style=\"color:#B45309; background-color:#FEF3C7; padding:6px; margin-bottom:4px;\">⚠ ")
                        .append(esc(warning)).append("</div>");
            }
        } else {
            sb.append("<div style=\"color:#B91C1C; background-color:#FEE2E2; padding:8px;\">")
                    .append(esc(result.message())).append("</div>");
        }

        // 2. 起终点与实时状态
        RealtimeSnapshot snapshot = result.snapshot();
        sb.append("<div style=\"font-size:11.5pt; font-weight:bold; color:#0F172A; margin-top:12px; margin-bottom:5px;\">起终点实时状态</div>");
        if (result.ok()) {
            appendBuildingCard(sb, "起点", result.start(), snapshot.statusOf(result.start().id()));
            appendBuildingCard(sb, "终点", result.end(), snapshot.statusOf(result.end().id()));
        } else {
            sb.append("<div style=\"color:#64748B; font-size:9pt;\">输入建筑名称后点击“开始导航”查看起终点实时状态。</div>");
        }

        // 3. 路线详情
        if (result.ok() && result.route() != null) {
            sb.append("<div style=\"font-size:11.5pt; font-weight:bold; color:#0F172A; margin-top:12px; margin-bottom:5px;\">路线详情</div>")
                    .append("<div style=\"background-color:#F8FAFC; padding:8px; margin-bottom:6px;\">")
                    .append("步行距离：<b>").append(Math.round(result.meters())).append(" 米</b><br/>")
                    .append("预计用时：约 <b>").append(result.walkMinutes()).append(" 分钟</b>（按 78 米/分钟）<br/>");
            if (!result.route().roadIds().isEmpty()) {
                sb.append("途经道路：").append(esc(String.join(" → ", result.route().roadIds())));
            } else {
                sb.append("起点与终点相同，无需通行");
            }
            sb.append("</div>");
        }

        // 4. 校园实时信息
        sb.append("<div style=\"font-size:11.5pt; font-weight:bold; color:#0F172A; margin-top:12px; margin-bottom:5px;\">校园实时信息</div>")
                .append("<div style=\"background-color:#F8FAFC; padding:8px; margin-bottom:6px;\">")
                .append("系统时间：<b>").append(esc(snapshot.formattedTime())).append("</b><br/>")
                .append("在校人数：约 <b>").append(snapshot.totalPeople()).append("</b> 人<br/>");
        for (String notice : snapshot.notices()) {
            sb.append("<span style=\"color:#64748B; font-size:9pt;\">· ").append(esc(notice)).append("</span><br/>");
        }
        sb.append("</div>");

        // 5. 建筑简介
        if (result.ok()) {
            sb.append("<div style=\"font-size:11.5pt; font-weight:bold; color:#0F172A; margin-top:12px; margin-bottom:5px;\">建筑小贴士</div>");
            appendDescription(sb, result.start());
            appendDescription(sb, result.end());
        }

        // 6. 扩展能力
        sb.append("<div style=\"font-size:11.5pt; font-weight:bold; color:#0F172A; margin-top:12px; margin-bottom:5px;\">扩展与模组（Mod）</div>")
                .append("<div style=\"background-color:#F8FAFC; padding:8px; margin-bottom:6px;\">")
                .append("建模模式：").append(esc(modeling.builder().modeName())).append("<br/>");
        for (CampusMod mod : mods.mods()) {
            sb.append("已装载模组：<b>").append(esc(mod.displayName())).append("</b> v")
                    .append(esc(mod.version()))
                    .append("<br/><span style=\"color:#64748B; font-size:9pt;\">").append(esc(mod.description())).append("</span><br/>");
        }
        for (TimelineScript script : mods.timelineScripts()) {
            sb.append("<span style=\"color:#64748B; font-size:9pt;\">时间线剧本：").append(esc(script.title()))
                    .append("（").append(script.events().size()).append(" 个事件）</span><br/>");
        }
        List<MotionPreset> presets = mods.motionPresets();
        if (!presets.isEmpty()) {
            sb.append("<span style=\"color:#64748B; font-size:9pt;\">运动预设：");
            for (int i = 0; i < presets.size(); i++) {
                if (i > 0) {
                    sb.append("、");
                }
                sb.append(esc(presets.get(i).displayName()));
            }
            sb.append("</span><br/>");
        }
        sb.append("<span style=\"color:#64748B; font-size:9pt;\">数据驱动：")
                .append(esc(world.id())).append("，建筑 ").append(world.buildings().size())
                .append(" · 道路 ").append(world.roads().size())
                .append(" · 扩展点 5 类（实时 / 人员 / 运动 / 时间线 / 场景钩子）</span>");
        sb.append("</div>");

        sb.append("<div style=\"color:#64748B; font-size:9pt;\" style=\"margin-top:14px;\">CampusGuider · 平面建模阶段</div>");
        sb.append("</body></html>");
        return sb.toString();
    }

    private void appendBuildingCard(StringBuilder sb, String role, Building building, BuildingStatus status) {
        sb.append("<div style=\"background-color:#F8FAFC; padding:8px; margin-bottom:6px;\"><b style=\"color:#0F172A;\">").append(role).append("：")
                .append(esc(building.name())).append("</b><br/>")
                .append("<span style=\"color:#64748B; font-size:9pt;\">类别：").append(esc(building.category().label()))
                .append(" · 高度 ").append(Math.round(building.heightMeters())).append(" 米 · ")
                .append(building.floors()).append(" 层</span><br/>")
                .append("实时状态：<b style=\"color:")
                .append(status.open() ? "#15803D" : "#B91C1C").append(";\">")
                .append(esc(status.summary())).append("</b></div>");
    }

    private void appendDescription(StringBuilder sb, Building building) {
        if (building.description() != null && !building.description().isBlank()) {
            sb.append("<div style=\"background-color:#F8FAFC; padding:8px; margin-bottom:6px;\"><b>").append(esc(building.name())).append("</b>：")
                    .append(esc(building.description())).append("</div>");
        }
    }

    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
