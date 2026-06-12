package net.atos.wcs.entity.cms;

/**
 * BpEmailId entity. @author MyEclipse Persistence Tools
 */
public class GacBpEmailId implements java.io.Serializable {

    // Fields
    private long businessPartnerId;
    private long emailSeq;

    // Constructors

    /** default constructor */
    public GacBpEmailId() {
    }

    /** full constructor */
    public GacBpEmailId(long businessPartnerId, long emailSeq) {
        this.businessPartnerId = businessPartnerId;
        this.emailSeq = emailSeq;
    }

    // Property accessors

    public long getBusinessPartnerId() {
        return this.businessPartnerId;
    }

    public void setBusinessPartnerId(long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public long getEmailSeq() {
        return this.emailSeq;
    }

    public void setEmailSeq(long emailSeq) {
        this.emailSeq = emailSeq;
    }

    @Override
    public boolean equals(Object other) {
        if ((this == other)) return true;
        if ((other == null)) return false;
        if (!(other instanceof GacBpEmailId)) return false;
        GacBpEmailId castOther = (GacBpEmailId) other;

        return (this.getBusinessPartnerId() == castOther.getBusinessPartnerId()) &&
               (this.getEmailSeq() == castOther.getEmailSeq());
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 37 * result + (int) this.getBusinessPartnerId();
        result = 37 * result + (int) this.getEmailSeq();
        return result;
    }

    @Override
    public String toString() {
        return "GacBpEmailId{" +
                "businessPartnerId=" + businessPartnerId +
                ", emailSeq=" + emailSeq +
                '}';
    }
}
