package campusguider.core.realtime;

import campusguider.core.model.CampusWorld;

import java.time.LocalDateTime;

/** 实时数据提供者执行时的上下文。 */
public record RealtimeContext(CampusWorld world, LocalDateTime now) {

    public double hourOfDay() {
        return now.getHour() + now.getMinute() / 60.0;
    }
}
