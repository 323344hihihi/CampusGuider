package campusguider.core.realtime;

/**
 * 实时信息数据源扩展点。
 * 流程图中“校园建筑数据 --根据系统时间--> 校园实时信息”的默认实现见 TimeBasedBuildingProvider；
 * 图里标为“待定”的第三类数据源，后续实现本接口并通过 Mod 注册即可接入。
 */
public interface RealtimeProvider {

    String id();

    String displayName();

    void contribute(RealtimeContext ctx, RealtimeSnapshot.Builder builder);
}
