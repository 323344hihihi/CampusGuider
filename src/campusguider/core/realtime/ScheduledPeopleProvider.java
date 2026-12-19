package campusguider.core.realtime;

import campusguider.core.model.Building;

import java.util.List;

/**
 * 默认人员信息数据源：模拟一个典型工作日的在校人员分布（按时间段动态加权）。
 * 未来可替换为门禁/一卡通/定位等真实 PeopleProvider。
 */
public final class ScheduledPeopleProvider implements PeopleProvider {

    private static final int BASE_POPULATION = 18000;

    @Override
    public String id() {
        return "builtin.scheduled-people";
    }

    @Override
    public void contribute(RealtimeContext ctx, RealtimeSnapshot.Builder b) {
        double h = ctx.hourOfDay();
        List<Building> buildings = ctx.world().buildings();
        double[] weight = new double[buildings.size()];
        double total = 0;
        for (int i = 0; i < buildings.size(); i++) {
            Building bd = buildings.get(i);
            double w = switch (bd.category()) {
                case APARTMENT -> (h >= 22 || h < 7) ? 6.0 : (h >= 12 && h < 14) ? 1.6 : 1.0;
                case DINING -> ((h >= 7 && h < 9) || (h >= 11.5 && h < 13) || (h >= 17 && h < 19)) ? 7.0 : 1.2;
                case TEACHING -> (h >= 8 && h < 12) || (h >= 14 && h < 18) ? 4.0 : (h >= 19 && h < 22) ? 2.5 : 0.4;
                case SPORTS -> (h >= 17 && h < 21) ? 2.2 : (h >= 6 && h < 8) ? 1.5 : 0.5;
                case ACTIVITY -> (h >= 16 && h < 21) ? 1.6 : 0.4;
                case SERVICE -> 0.6;
                default -> 0.5;
            };
            // 用 id 的哈希做稳定的轻微扰动，让分布不至于完全平均
            double jitter = 0.85 + 0.3 * ((Math.floorMod(bd.id().hashCode(), 100)) / 100.0);
            weight[i] = w * jitter;
            total += weight[i];
        }
        double activePopulation = BASE_POPULATION * activityFactor(h);
        for (int i = 0; i < buildings.size(); i++) {
            int count = (int) Math.round(activePopulation * weight[i] / Math.max(1e-6, total));
            b.addPeople(buildings.get(i).id(), count);
        }
        b.addNotice("在校人数约 " + Math.round(activePopulation / 10) * 10 + " 人（模拟人员分布）");
    }

    private double activityFactor(double h) {
        if (h < 6) {
            return 0.25;
        }
        if (h < 8) {
            return 0.55;
        }
        if (h < 22) {
            return 0.95;
        }
        return 0.5;
    }
}
