package net.atos.wcs.entity.cms;

/**
 * BpBankId entity. @author MyEclipse Persistence Tools
 */
public class GacBpBankId implements java.io.Serializable {

    // Fields
    private long businessPartnerId;
    private long accountSeq;

    // Constructors

    /** default constructor */
    public GacBpBankId() {
    }

    /** full constructor */
    public GacBpBankId(long businessPartnerId, long accountSeq) {
        this.businessPartnerId = businessPartnerId;
        this.accountSeq = accountSeq;
    }

    // Property accessors

    public long getBusinessPartnerId() {
        return this.businessPartnerId;
    }

    public void setBusinessPartnerId(long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public long getAccountSeq() {
        return this.accountSeq;
    }

    public void setAccountSeq(long accountSeq) {
        this.accountSeq = accountSeq;
    }

    @Override
    public boolean equals(Object other) {
        if ((this == other)) return true;
        if ((other == null)) return false;
        if (!(other instanceof GacBpBankId)) return false;
        GacBpBankId castOther = (GacBpBankId) other;

        return (this.getBusinessPartnerId() == castOther.getBusinessPartnerId()) &&
               (this.getAccountSeq() == castOther.getAccountSeq());
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 37 * result + (int) this.getBusinessPartnerId();
        result = 37 * result + (int) this.getAccountSeq();
        return result;
    }

    @Override
    public String toString() {
        return "GacBpBankId{" +
                "businessPartnerId=" + businessPartnerId +
                ", accountSeq=" + accountSeq +
                '}';
    }
}
