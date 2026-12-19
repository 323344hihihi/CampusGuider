package campusguider.core.realtime;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 校园实时信息快照：由建筑数据（按系统时间）、人员信息以及未来的“待定”数据源汇聚而成。
 * 流程图中“校园实时信息”节点对应的数据载体。
 */
public final class RealtimeSnapshot {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final LocalDateTime time;
    private final Map<String, BuildingStatus> statuses;
    private final Map<String, Integer> peopleByBuilding;
    private final List<String> notices;

    private RealtimeSnapshot(Builder b) {
        this.time = b.time;
        this.statuses = Collections.unmodifiableMap(new LinkedHashMap<>(b.statuses));
        this.peopleByBuilding = Collections.unmodifiableMap(new LinkedHashMap<>(b.peopleByBuilding));
        this.notices = List.copyOf(b.notices);
    }

    public LocalDateTime time() {
        return time;
    }

    public String formattedTime() {
        return FMT.format(time);
    }

    public Map<String, BuildingStatus> statuses() {
        return statuses;
    }

    public Map<String, Integer> peopleByBuilding() {
        return peopleByBuilding;
    }

    public List<String> notices() {
        return notices;
    }

    public int totalPeople() {
        int sum = 0;
        for (int n : peopleByBuilding.values()) {
            sum += n;
        }
        return sum;
    }

    public BuildingStatus statusOf(String buildingId) {
        return statuses.getOrDefault(buildingId, new BuildingStatus(true, 0, "暂无数据"));
    }

    public static Builder builder(LocalDateTime time) {
        return new Builder(time);
    }

    public static final class Builder {
        private final LocalDateTime time;
        private final Map<String, BuildingStatus> statuses = new LinkedHashMap<>();
        private final Map<String, Integer> peopleByBuilding = new LinkedHashMap<>();
        private final List<String> notices = new ArrayList<>();

        private Builder(LocalDateTime time) {
            this.time = time;
        }

        public Builder putStatus(String buildingId, BuildingStatus status) {
            statuses.put(buildingId, status);
            return this;
        }

        public Builder addPeople(String buildingId, int count) {
            peopleByBuilding.merge(buildingId, Math.max(0, count), Integer::sum);
            return this;
        }

        public Builder addNotice(String notice) {
            if (notice != null && !notice.isBlank()) {
                notices.add(notice);
            }
            return this;
        }

        public RealtimeSnapshot build() {
            return new RealtimeSnapshot(this);
        }
    }
}
