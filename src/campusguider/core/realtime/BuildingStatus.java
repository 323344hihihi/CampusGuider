package campusguider.core.realtime;

/** 建筑实时状态：是否开放、拥挤程度（0 空闲 ~ 3 拥挤）、说明文字。 */
public record BuildingStatus(boolean open, int crowdLevel, String note) {

    public String crowdLabel() {
        return switch (Math.max(0, Math.min(3, crowdLevel))) {
            case 3 -> "拥挤";
            case 2 -> "较多";
            case 1 -> "适中";
            default -> "空闲";
        };
    }

    public String summary() {
        return (open ? "开放" : "已关闭") + " · " + crowdLabel() + (note == null || note.isBlank() ? "" : " · " + note);
    }
}
