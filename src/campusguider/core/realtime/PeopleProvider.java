package campusguider.core.realtime;

/** 校园人员信息数据源扩展点（流程图中“校园人员信息”数据源）。 */
public interface PeopleProvider {

    String id();

    void contribute(RealtimeContext ctx, RealtimeSnapshot.Builder builder);
}
