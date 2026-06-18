package com.worldline.wcs.base.jpa.cms;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class GacBpEmploymentId implements Serializable {

    private Long bpPrimaryId;
    private Long bpSecondaryId;
    private String relationshipCde;
    private Date etlDate;

    public GacBpEmploymentId() {
    }
    public Long getBpPrimaryId() {        return bpPrimaryId;    }    public void setBpPrimaryId(Long bpPrimaryId) {        this.bpPrimaryId = bpPrimaryId;    }    public Long getBpSecondaryId() {        return bpSecondaryId;    }    public void setBpSecondaryId(Long bpSecondaryId) {        this.bpSecondaryId = bpSecondaryId;    }    public String getRelationshipCde() {        return relationshipCde;    }    public void setRelationshipCde(String relationshipCde) {        this.relationshipCde = relationshipCde;    }    public Date getEtlDate() {        return etlDate;    }    public void setEtlDate(Date etlDate) {        this.etlDate = etlDate;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GacBpEmploymentId that)) {
            return false;
        }
        return Objects.equals(bpPrimaryId, that.bpPrimaryId) && Objects.equals(bpSecondaryId, that.bpSecondaryId) && Objects.equals(relationshipCde, that.relationshipCde) && Objects.equals(etlDate, that.etlDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bpPrimaryId, bpSecondaryId, relationshipCde, etlDate);
    }
}
