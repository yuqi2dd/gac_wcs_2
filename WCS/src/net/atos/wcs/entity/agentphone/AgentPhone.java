package net.atos.wcs.entity.agentphone;
// default package

import java.util.Date;


/**
 * AgentPhone entity. @author MyEclipse Persistence Tools
 */

public class AgentPhone  implements java.io.Serializable {


    // Fields    
	 private String sapId;
     private String phoneNo;
     private String isValid;
     private String updateUserId;
     private Date updateDt;


    // Constructors

    /** default constructor */
    public AgentPhone() {
    }


   
    // Property accessors
    
    public String getSapId() {
        return this.sapId;
    }
    
    public void setSapId(String sapId) {
        this.sapId = sapId;
    }

    public String getPhoneNo() {
        return this.phoneNo;
    }
    
    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getIsValid() {
        return this.isValid;
    }
    
    public void setIsValid(String isValid) {
        this.isValid = isValid;
    }

    public String getUpdateUserId() {
        return this.updateUserId;
    }
    
    public void setUpdateUserId(String updateUserId) {
        this.updateUserId = updateUserId;
    }

    public Date getUpdateDt() {
        return this.updateDt;
    }
    
    public void setUpdateDt(Date updateDt) {
        this.updateDt = updateDt;
    }
   








}