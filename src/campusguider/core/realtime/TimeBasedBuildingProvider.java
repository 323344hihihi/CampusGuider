package campusguider.core.realtime;

import campusguider.core.model.Building;

/**
 * 默认实时数据源：根据系统时间与建筑类别/名称推算开放状态与拥挤度。
 * 后续可由真实教务/场馆接口的 RealtimeProvider 覆盖或补充。
 */
public final class TimeBasedBuildingProvider implements RealtimeProvider {

    @Override
    public String id() {
        return "builtin.time-building";
    }

    @Override
    public String displayName() {
        return "建筑时间状态（内置）";
    }

    @Override
    public void contribute(RealtimeContext ctx, RealtimeSnapshot.Builder b) {
        double h = ctx.hourOfDay();
        int minuteOfDay = ctx.now().getHour() * 60 + ctx.now().getMinute();
        for (Building building : ctx.world().buildings()) {
            String name = building.name();
            BuildingStatus status;
            switch (building.category()) {
                case DINING -> {
                    boolean open = minuteOfDay >= 6 * 60 && minuteOfDay < 22 * 60;
                    boolean peak = (minuteOfDay >= 7 * 60 && minuteOfDay < 9 * 60)
                            || (minuteOfDay >= 11 * 60 && minuteOfDay < 13 * 60)
                            || (minuteOfDay >= 17 * 60 && minuteOfDay < 19 * 60);
                    boolean busy = (minuteOfDay >= 9 * 60 && minuteOfDay < 11 * 60)
                            || (minuteOfDay >= 13 * 60 && minuteOfDay < 17 * 60)
                            || (minuteOfDay >= 19 * 60 && minuteOfDay < 21 * 60);
                    int crowd = !open ? 0 : peak ? 3 : busy ? 2 : 1;
                    String note = !open ? "非营业时间" : peak ? "用餐高峰" : busy ? "人流较多" : "错峰时段";
                    status = new BuildingStatus(open, crowd, note);
                }
                case TEACHING -> {
                    boolean library = name.contains("图书馆") || name.contains("实验") || name.contains("教楼")
                            || name.contains("文理") || name.contains("工科") || name.contains("基础") || name.contains("综合");
                    boolean open = library
                            ? minuteOfDay >= 7 * 60 + 30 && minuteOfDay < 22 * 60 + 30
                            : minuteOfDay >= 7 * 60 && minuteOfDay < 22 * 60;
                    boolean peak = ctx.now().getDayOfWeek().getValue() <= 5
                            && ((minuteOfDay >= 8 * 60 && minuteOfDay < 12 * 60)
                            || (minuteOfDay >= 14 * 60 && minuteOfDay < 18 * 60));
                    int crowd = !open ? 0 : peak ? 3 : 2;
                    String note = !open ? "已闭馆" : peak ? "上课高峰" : "自习时段";
                    status = new BuildingStatus(open, crowd, note);
                }
                case SPORTS -> {
                    boolean open = minuteOfDay >= 6 * 60 && minuteOfDay < 22 * 60;
                    boolean peak = minuteOfDay >= 17 * 60 && minuteOfDay < 21 * 60;
                    int crowd = !open ? 0 : peak ? 3 : (h >= 6 && h < 9 ? 2 : 1);
                    String note = !open ? "已闭馆" : peak ? "运动高峰" : "开放中";
                    status = new BuildingStatus(open, crowd, note);
                }
                case ACTIVITY -> {
                    boolean open = minuteOfDay >= 6 * 60 && minuteOfDay < 22 * 60;
                    int crowd = !open ? 0 : (h >= 16 && h < 21 ? 2 : 1);
                    String note = !open ? "已关闭" : (h >= 16 && h < 21 ? "活动时段" : "开放中");
                    status = new BuildingStatus(open, crowd, note);
                }
                case SERVICE -> {
                    boolean hospital = name.contains("医院");
                    boolean open = hospital || (minuteOfDay >= 8 * 60 && minuteOfDay < 20 * 60);
                    status = new BuildingStatus(open, 1, hospital ? "24 小时值班" : (open ? "正常营业" : "已休息"));
                }
                case APARTMENT -> {
                    int crowd = (h >= 21 || h < 7) ? 2 : 1;
                    status = new BuildingStatus(true, crowd, (h >= 21 || h < 7) ? "归寝时段" : "正常通行");
                }
                default -> status = new BuildingStatus(true, 1, "开放中");
            }
            b.putStatus(building.id(), status);
        }
        b.addNotice("实时状态由系统时间（" + ctx.now().getHour() + ":" + String.format("%02d", ctx.now().getMinute())
                + "）推算，可替换为真实接口数据源");
    }
}
