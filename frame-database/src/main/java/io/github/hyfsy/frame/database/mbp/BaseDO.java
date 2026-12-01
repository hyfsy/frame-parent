
package io.github.hyfsy.frame.database.mbp;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.*;
import io.github.hyfsy.frame.database.mbp.compatible.Model;

public abstract class BaseDO<T extends Model<T>> extends Model<T> {

    // , typeHandler=io.github.hyfsy.demo.database.config.ByteArrayToStringTypeHandler
    public static final String EL_UUID_HANDLER = ", jdbcType=BINARY";

    @TableId("c_id")
    @TableField(value = "c_id", fill = FieldFill.INSERT)
    private Long id;
    // @TableField(value = "c_uuid", fill = FieldFill.INSERT, el = "uuid" + EL_UUID_HANDLER) // uuid需要指定jdbcType，否则会走默认的String处理
    // private String uuid;
    // @TableField(value = "c_his_uuid", el = "hisUuid" + EL_UUID_HANDLER) // uuid需要指定jdbcType，否则会走默认的String处理
    // private String hisUuid;

    @TableField(value = "c_creator_id", fill = FieldFill.INSERT)
    private Long creatorId;
    @TableField(value = "c_created_timestamp", fill = FieldFill.INSERT)
    private Date createdTimestamp;
    @TableField(value = "c_modifier_id", fill = FieldFill.INSERT_UPDATE)
    private Long modifierId;
    @TableField(value = "c_modified_timestamp", fill = FieldFill.INSERT_UPDATE)
    private Date modifiedTimestamp;

    // @TableField(value = MBPConstants.ORGANIZATION_ID, fill = FieldFill.INSERT)
    // private Long organizationId;
    // @TableField(value = MBPConstants.TENANT_ID, fill = FieldFill.INSERT)
    // private Long tenantId;

    @Version
    @TableField(value = "c_revision", fill = FieldFill.INSERT)
    private Integer revision;
    @TableLogic
    @TableField(value = "c_is_deleted", fill = FieldFill.INSERT)
    private Boolean deleted;

    @Override
    protected Serializable pkVal() {
        return getId();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}
