package net.atos.wcs.entity.repossessionentry;

import java.util.Date;


/**
 * RepossEntry entity. @author MyEclipse Persistence Tools
 */

public class RedeemRegister  implements java.io.Serializable {


    // Fields    

     private String caseId;
     private String contractNo;
     private String carHandleMode;
     private Date carPutTime;
     private Double transactionPrice;
     private Date optTime;
     private String optUser;
     private String optPosition;

    // Constructors

    /** default constructor */
    public RedeemRegister() {
    }

	/** minimal constructor */
    public RedeemRegister(String caseId) {
        this.caseId = caseId;
    }
    
    public String getContractNo() {
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	public String getCarHandleMode() {
		return carHandleMode;
	}

	public void setCarHandleMode(String carHandleMode) {
		this.carHandleMode = carHandleMode;
	}

	public Date getCarPutTime() {
		return carPutTime;
	}

	public void setCarPutTime(Date carPutTime) {
		this.carPutTime = carPutTime;
	}

	public Double getTransactionPrice() {
		return transactionPrice;
	}

	public void setTransactionPrice(Double transactionPrice) {
		this.transactionPrice = transactionPrice;
	}

	public Date getOptTime() {
		return optTime;
	}

	public void setOptTime(Date optTime) {
		this.optTime = optTime;
	}

	public String getOptUser() {
		return optUser;
	}

	public void setOptUser(String optUser) {
		this.optUser = optUser;
	}

	public String getOptPosition() {
		return optPosition;
	}

	public void setOptPosition(String optPosition) {
		this.optPosition = optPosition;
	}

	/** full constructor */
    public RedeemRegister(String caseId, String contractNo,String carHandleMode,Date carPutTime,Double transactionPrice,Date optTime,String optUser,String optPosition) {
        this.caseId = caseId;
    }

   
    // Property accessors

    public String getCaseId() {
        return this.caseId;
    }
    
    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }



}