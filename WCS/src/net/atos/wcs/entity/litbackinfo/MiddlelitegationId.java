package net.atos.wcs.entity.litbackinfo;

import java.math.BigDecimal;


/**
 * MiddlelitegationId entity. @author MyEclipse Persistence Tools
 */

public class MiddlelitegationId  implements java.io.Serializable {


    // Fields    

     private Long seqno;
     private String contractno;
    


    // Constructors

    /** default constructor */
    public MiddlelitegationId() {
    }

	/** minimal constructor */
    public MiddlelitegationId(Long seqno) {
        this.seqno = seqno;
    }

	

	public Long getSeqno() {
		return seqno;
	}

	public void setSeqno(Long seqno) {
		this.seqno = seqno;
	}

	public String getContractno() {
		return contractno;
	}

	public void setContractno(String contractno) {
		this.contractno = contractno;
	}
    
}