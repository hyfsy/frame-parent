
package io.github.hyfsy.frame.message.transaction.table;

import java.util.Date;

public class TransactionMessage {

    private Long id;
    private String type;
    private String content;
    private String contentType;
    private String headers;
    private Integer status;
    private String ex;
    private String service;
    private Integer retryTime;
    private String sendType;
    private String ext;

    private Long traceId;
    private Long creatorId;
    private Date createdTimestamp;
    private Long modifierId;
    private Date modifiedTimestamp;
    private Integer revision;
    private Boolean deleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getHeaders() {
        return headers;
    }

    public void setHeaders(String headers) {
        this.headers = headers;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getEx() {
        return ex;
    }

    public void setEx(String ex) {
        this.ex = ex;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public Integer getRetryTime() {
        return retryTime;
    }

    public void setRetryTime(Integer retryTime) {
        this.retryTime = retryTime;
    }

    public String getSendType() {
        return sendType;
    }

    public void setSendType(String sendType) {
        this.sendType = sendType;
    }

    public String getExt() {
        return ext;
    }

    public void setExt(String ext) {
        this.ext = ext;
    }

    public Long getTraceId() {
        return traceId;
    }

    public void setTraceId(Long traceId) {
        this.traceId = traceId;
    }

    public Long getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Long creatorId) {
        this.creatorId = creatorId;
    }

    public Date getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(Date createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public Long getModifierId() {
        return modifierId;
    }

    public void setModifierId(Long modifierId) {
        this.modifierId = modifierId;
    }

    public Date getModifiedTimestamp() {
        return modifiedTimestamp;
    }

    public void setModifiedTimestamp(Date modifiedTimestamp) {
        this.modifiedTimestamp = modifiedTimestamp;
    }

    public Integer getRevision() {
        return revision;
    }

    public void setRevision(Integer revision) {
        this.revision = revision;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        return "TxMessage{" + "id=" + id + ", type='" + type + '\'' + ", content='" + content + '\'' + ", contentType='"
            + contentType + '\'' + ", headers='" + headers + '\'' + ", status=" + status + ", ex='" + ex + '\''
            + ", service='" + service + '\'' + ", retryTime=" + retryTime + ", sendType='" + sendType + '\'' + ", ext='"
            + ext + '\'' + ", traceId=" + traceId + ", creatorId=" + creatorId + ", createdTimestamp="
            + createdTimestamp + ", modifierId=" + modifierId + ", modifiedTimestamp=" + modifiedTimestamp
            + ", revision=" + revision + ", deleted=" + deleted + '}';
    }

    public static class Status {

        public static final int WAIT_SEND = 0;

        public static final int SENDING = 10;

        public static final int SUCCEED = 20;
        public static final int FAILED = 30;
    }
}
