package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity;

public class SwimmingLane {

    private String regionId;
    private Long id;
    private String name;
    private Long groupId;
    /**
     * 该泳道内的匹配的流量去往的目标标签
     * <p>
     * 用来给请求打标，符合条件的请求经过网关应用时，会被打上此处指定的标记
     */
    private String tag;
    private Boolean enable;
    private Boolean enableRules;
    /**
     * 子级条数 <= 10
     */
    private String entryRules;

    public String getRegionId() {
        return regionId;
    }

    public void setRegionId(String regionId) {
        this.regionId = regionId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public Boolean getEnable() {
        return enable;
    }

    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    public Boolean getEnableRules() {
        return enableRules;
    }

    public void setEnableRules(Boolean enableRules) {
        this.enableRules = enableRules;
    }

    public String getEntryRules() {
        return entryRules;
    }

    public void setEntryRules(String entryRules) {
        this.entryRules = entryRules;
    }
}
