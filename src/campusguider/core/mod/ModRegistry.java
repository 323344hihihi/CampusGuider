package campusguider.core.mod;

import campusguider.core.modeling.SceneHook;
import campusguider.core.realtime.PeopleProvider;
import campusguider.core.realtime.RealtimeProvider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Mod 注册表：收集所有模组贡献的扩展点，供实时服务与建模函数消费。 */
public final class ModRegistry implements ModContext {

    private final List<CampusMod> mods = new ArrayList<>();
    private final Map<String, RealtimeProvider> realtimeProviders = new LinkedHashMap<>();
    private final Map<String, PeopleProvider> peopleProviders = new LinkedHashMap<>();
    private final Map<String, MotionPreset> motionPresets = new LinkedHashMap<>();
    private final Map<String, TimelineScript> timelineScripts = new LinkedHashMap<>();
    private final Map<String, SceneHook> sceneHooks = new LinkedHashMap<>();

    public void install(CampusMod mod) {
        mods.add(mod);
        mod.apply(this);
    }

    @Override
    public void registerRealtimeProvider(RealtimeProvider provider) {
        realtimeProviders.put(provider.id(), provider);
    }

    @Override
    public void registerPeopleProvider(PeopleProvider provider) {
        peopleProviders.put(provider.id(), provider);
    }

    @Override
    public void registerMotionPreset(MotionPreset preset) {
        motionPresets.put(preset.id(), preset);
    }

    @Override
    public void registerTimelineScript(TimelineScript script) {
        timelineScripts.put(script.id(), script);
    }

    @Override
    public void registerSceneHook(SceneHook hook) {
        sceneHooks.put(hook.id(), hook);
    }

    public List<CampusMod> mods() {
        return Collections.unmodifiableList(mods);
    }

    public List<RealtimeProvider> realtimeProviders() {
        return List.copyOf(realtimeProviders.values());
    }

    public List<PeopleProvider> peopleProviders() {
        return List.copyOf(peopleProviders.values());
    }

    public List<MotionPreset> motionPresets() {
        return List.copyOf(motionPresets.values());
    }

    public List<TimelineScript> timelineScripts() {
        return List.copyOf(timelineScripts.values());
    }

    public List<SceneHook> sceneHooks() {
        return List.copyOf(sceneHooks.values());
    }
}
