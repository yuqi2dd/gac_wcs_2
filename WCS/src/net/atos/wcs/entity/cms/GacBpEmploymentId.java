package net.atos.wcs.entity.cms;

import java.util.Date;

/**
 * BpEmploymentId entity. @author MyEclipse Persistence Tools
 */
public class GacBpEmploymentId implements java.io.Serializable {

    // Fields
    private long bpPrimaryId;
    private long bpSecondaryId;
    private String relationshipCde;
    private Date etlDate;

    // Constructors

    /** default constructor */
    public GacBpEmploymentId() {
    }

    /** full constructor */
    public GacBpEmploymentId(long bpPrimaryId, long bpSecondaryId, String relationshipCde, Date etlDate) {
        this.bpPrimaryId = bpPrimaryId;
        this.bpSecondaryId = bpSecondaryId;
        this.relationshipCde = relationshipCde;
        this.etlDate = etlDate;
    }

    // Property accessors

    public long getBpPrimaryId() {
        return this.bpPrimaryId;
    }

    public void setBpPrimaryId(long bpPrimaryId) {
        this.bpPrimaryId = bpPrimaryId;
    }

    public long getBpSecondaryId() {
        return this.bpSecondaryId;
    }

    public void setBpSecondaryId(long bpSecondaryId) {
        this.bpSecondaryId = bpSecondaryId;
    }

    public String getRelationshipCde() {
        return this.relationshipCde;
    }

    public void setRelationshipCde(String relationshipCde) {
        this.relationshipCde = relationshipCde;
    }

    public Date getEtlDate() {
        return this.etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }

    @Override
    public boolean equals(Object other) {
        if ((this == other)) return true;
        if ((other == null)) return false;
        if (!(other instanceof GacBpEmploymentId)) return false;
        GacBpEmploymentId castOther = (GacBpEmploymentId) other;

        return (this.getBpPrimaryId() == castOther.getBpPrimaryId()) &&
               (this.getBpSecondaryId() == castOther.getBpSecondaryId()) &&
               ((this.getRelationshipCde() == castOther.getRelationshipCde()) || 
                (this.getRelationshipCde() != null && castOther.getRelationshipCde() != null && 
                 this.getRelationshipCde().equals(castOther.getRelationshipCde()))) &&
               ((this.getEtlDate() == castOther.getEtlDate()) ||
                (this.getEtlDate() != null && castOther.getEtlDate() != null &&
                 this.getEtlDate().equals(castOther.getEtlDate())));
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 37 * result + (int) this.getBpPrimaryId();
        result = 37 * result + (int) this.getBpSecondaryId();
        result = 37 * result + ((getRelationshipCde() == null) ? 0 : this.getRelationshipCde().hashCode());
        result = 37 * result + ((getEtlDate() == null) ? 0 : this.getEtlDate().hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "GacBpEmploymentId{" +
                "bpPrimaryId=" + bpPrimaryId +
                ", bpSecondaryId=" + bpSecondaryId +
                ", relationshipCde='" + relationshipCde + '\'' +
                ", etlDate=" + etlDate +
                '}';
    }
}
