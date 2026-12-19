package campusguider.core.realtime;

import campusguider.core.model.CampusWorld;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 校园实时信息服务：聚合建筑时间状态、人员信息与扩展数据源，生成 RealtimeSnapshot。
 */
public final class RealtimeService {

    private final CampusWorld world;
    private final List<RealtimeProvider> realtimeProviders;
    private final List<PeopleProvider> peopleProviders;
    private final Clock clock;

    public RealtimeService(CampusWorld world, List<RealtimeProvider> realtimeProviders,
                           List<PeopleProvider> peopleProviders, Clock clock) {
        this.world = world;
        this.realtimeProviders = List.copyOf(realtimeProviders);
        this.peopleProviders = List.copyOf(peopleProviders);
        this.clock = clock == null ? Clock.systemDefaultZone() : clock;
    }

    /** 使用默认数据源（建筑时间状态 + 模拟人员分布）创建服务。 */
    public static RealtimeService withDefaults(CampusWorld world) {
        return new RealtimeService(world,
                new ArrayList<>(List.of(new TimeBasedBuildingProvider())),
                new ArrayList<>(List.of(new ScheduledPeopleProvider())),
                Clock.systemDefaultZone());
    }

    public RealtimeSnapshot snapshot() {
        return snapshot(LocalDateTime.now(clock));
    }

    public RealtimeSnapshot snapshot(LocalDateTime now) {
        RealtimeContext ctx = new RealtimeContext(world, now);
        RealtimeSnapshot.Builder builder = RealtimeSnapshot.builder(now);
        for (RealtimeProvider provider : realtimeProviders) {
            provider.contribute(ctx, builder);
        }
        for (PeopleProvider provider : peopleProviders) {
            provider.contribute(ctx, builder);
        }
        return builder.build();
    }
}
