package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity;

public class Application {

    private String regionId;
    private String namespaceId;
    private String id;
    private String name;
    private String source;
    private Boolean sentinelEnable;
    private Boolean switchEnable;
    private String tags;
    private String extraInfo; // readonly

    public String getRegionId() {
        return regionId;
    }

    public void setRegionId(String regionId) {
        this.regionId = regionId;
    }

    public String getNamespaceId() {
        return namespaceId;
    }

    public void setNamespaceId(String namespaceId) {
        this.namespaceId = namespaceId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Boolean getSentinelEnable() {
        return sentinelEnable;
    }

    public void setSentinelEnable(Boolean sentinelEnable) {
        this.sentinelEnable = sentinelEnable;
    }

    public Boolean getSwitchEnable() {
        return switchEnable;
    }

    public void setSwitchEnable(Boolean switchEnable) {
        this.switchEnable = switchEnable;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getExtraInfo() {
        return extraInfo;
    }

    public void setExtraInfo(String extraInfo) {
        this.extraInfo = extraInfo;
    }
}
