package net.atos.wcs.entity.archive;

import java.util.Date;

/**
 * BP同步白名单临时表实体类
 * 对应表：PM_SYSNC_BP_TEMP
 * 用于WCS中间库数据同步功能，存储白名单BP清单
 */
public class PmSyncBpTemp implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    // Fields
    private String businessPartnerId;     // 业务伙伴ID
    private Date createTime;              // 创建时间

    // Constructors

    /**
     * default constructor
     */
    public PmSyncBpTemp() {
    }

    /**
     * constructor with required fields
     */
    public PmSyncBpTemp(String businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    /**
     * full constructor
     */
    public PmSyncBpTemp(String businessPartnerId, Date createTime) {
        this.businessPartnerId = businessPartnerId;
        this.createTime = createTime;
    }

    // Property accessors


    public String getBusinessPartnerId() {
        return this.businessPartnerId;
    }

    public void setBusinessPartnerId(String businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

}
