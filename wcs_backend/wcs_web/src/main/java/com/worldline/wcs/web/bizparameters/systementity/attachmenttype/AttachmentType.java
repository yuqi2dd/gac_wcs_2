package com.worldline.wcs.web.bizparameters.systementity.attachmenttype;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_ATMT_TYPE")
public class AttachmentType {

    @Id
    @Column(name = "TYP_ID", length = 4, nullable = false)
    private String typId;

    @Column(name = "TYP_NAME", length = 60, nullable = false)
    private String typName;

    @Column(name = "ISVALID", length = 1, nullable = false)
    private String isvalid;

    @Column(name = "TYP_DESC", length = 90)
    private String typDesc;

    public String getTypId() {
        return typId;
    }

    public void setTypId(String typId) {
        this.typId = typId;
    }

    public String getTypName() {
        return typName;
    }

    public void setTypName(String typName) {
        this.typName = typName;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }

    public String getTypDesc() {
        return typDesc;
    }

    public void setTypDesc(String typDesc) {
        this.typDesc = typDesc;
    }
}
