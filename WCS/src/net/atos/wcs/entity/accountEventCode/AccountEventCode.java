package net.atos.wcs.entity.accountEventCode;

import java.util.Date;



/**
 * AccountEventCode entity. @author MyEclipse Persistence Tools
 */

public class AccountEventCode  implements java.io.Serializable {


    // Fields    

     private String eventKey;
     private String mainEventType;
     private String mainEventDec;
     private String subEventType;
     private String subEventDec;
     private String amountCode;
     private String amountDec;
     private String updateUserId;
	 private Date updateDt;

    // Constructors

    /** default constructor */
    public AccountEventCode() {
    }

 

   
    // Property accessors

    public String getEventKey() {
        return this.eventKey;
    }
    
    public void setEventKey(String eventKey) {
        this.eventKey = eventKey;
    }

    public String getMainEventType() {
        return this.mainEventType;
    }
    
    public void setMainEventType(String mainEventType) {
        this.mainEventType = mainEventType;
    }

    public String getMainEventDec() {
        return this.mainEventDec;
    }
    
    public void setMainEventDec(String mainEventDec) {
        this.mainEventDec = mainEventDec;
    }

    public String getSubEventType() {
        return this.subEventType;
    }
    
    public void setSubEventType(String subEventType) {
        this.subEventType = subEventType;
    }

    public String getSubEventDec() {
        return this.subEventDec;
    }
    
    public void setSubEventDec(String subEventDec) {
        this.subEventDec = subEventDec;
    }

    public String getAmountCode() {
        return this.amountCode;
    }
    
    public void setAmountCode(String amountCode) {
        this.amountCode = amountCode;
    }

    public String getAmountDec() {
        return this.amountDec;
    }
    
    public void setAmountDec(String amountDec) {
        this.amountDec = amountDec;
    }
   
    public String getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(String updateUserId) {
		this.updateUserId = updateUserId;
	}
	
	public Date getUpdateDt() {
		return updateDt;
	}

	public void setUpdateDt(Date updateDt) {
		this.updateDt = updateDt;
	}







}