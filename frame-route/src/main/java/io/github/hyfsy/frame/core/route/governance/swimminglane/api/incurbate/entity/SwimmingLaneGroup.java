package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity;

public class SwimmingLaneGroup {

    private String regionId;
    private String namespaceId;
    private Long id;
    private String name;
    /**
     * 0: 失效
     * 1: 生效
     */
    private Integer status;
    /**
     * 来源系统:id
     * <p>
     * mse:${mse 应用 id}
     * mse-gw:${mse 云原生网关 id}
     * apig:${云原生 API 网关 id}
     */
    private String entryAppId;
    /**
     * ","分隔
     */
    private String appIds;
    private Boolean messageQueueGrayEnable;
    /**
     * Server/Client
     */
    private String messageQueueFilterSide;
    /**
     * 是否开启记录请求详情
     */
    private Boolean recordCanaryDetail;
    /**
     * 0: 按请求内容路由
     * 1: 按比例路由
     */
    private Integer canaryModel;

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getEntryAppId() {
        return entryAppId;
    }

    public void setEntryAppId(String entryAppId) {
        this.entryAppId = entryAppId;
    }

    public String getAppIds() {
        return appIds;
    }

    public void setAppIds(String appIds) {
        this.appIds = appIds;
    }

    public Boolean getMessageQueueGrayEnable() {
        return messageQueueGrayEnable;
    }

    public void setMessageQueueGrayEnable(Boolean messageQueueGrayEnable) {
        this.messageQueueGrayEnable = messageQueueGrayEnable;
    }

    public String getMessageQueueFilterSide() {
        return messageQueueFilterSide;
    }

    public void setMessageQueueFilterSide(String messageQueueFilterSide) {
        this.messageQueueFilterSide = messageQueueFilterSide;
    }

    public Boolean getRecordCanaryDetail() {
        return recordCanaryDetail;
    }

    public void setRecordCanaryDetail(Boolean recordCanaryDetail) {
        this.recordCanaryDetail = recordCanaryDetail;
    }

    public Integer getCanaryModel() {
        return canaryModel;
    }

    public void setCanaryModel(Integer canaryModel) {
        this.canaryModel = canaryModel;
    }
}
