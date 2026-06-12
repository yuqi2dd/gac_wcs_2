package net.atos.wcs.entity.litbackinfo;

import java.math.BigDecimal;



/**
 * Middlelitegation entity. @author MyEclipse Persistence Tools
 */

public class Middlelitegation  implements java.io.Serializable {


    // Fields    

     private MiddlelitegationId id;
     private String caseId;
     private String bprole;
     private Double petitionamount;
     private String requesttype;
     private String requestdate;
     private String requestime;
     private String requestuserid;
     private String reqeustusername;
     private String requeststatus;
     private String message;

    // Constructors

    /** default constructor */
    public Middlelitegation() {
    }

    
    /** full constructor */
    public Middlelitegation(MiddlelitegationId id) {
        this.id = id;
    }

   
    // Property accessors

    public MiddlelitegationId getId() {
        return this.id;
    }
    
    public void setId(MiddlelitegationId id) {
        this.id = id;
    }

    public String getBprole() {
        return this.bprole;
    }
    
    public void setBprole(String bprole) {
        this.bprole = bprole;
    }

    public Double getPetitionamount() {
        return this.petitionamount;
    }
    
    public void setPetitionamount(Double petitionamount) {
        this.petitionamount = petitionamount;
    }

    public String getRequesttype() {
        return this.requesttype;
    }
    
    public void setRequesttype(String requesttype) {
        this.requesttype = requesttype;
    }

    public String getRequestdate() {
        return this.requestdate;
    }
    
    public void setRequestdate(String requestdate) {
        this.requestdate = requestdate;
    }

    public String getRequestime() {
        return this.requestime;
    }
    
    public void setRequestime(String requestime) {
        this.requestime = requestime;
    }

    public String getRequestuserid() {
        return this.requestuserid;
    }
    
    public void setRequestuserid(String requestuserid) {
        this.requestuserid = requestuserid;
    }

    public String getReqeustusername() {
        return this.reqeustusername;
    }
    
    public void setReqeustusername(String reqeustusername) {
        this.reqeustusername = reqeustusername;
    }

    public String getRequeststatus() {
        return this.requeststatus;
    }
    
    public void setRequeststatus(String requeststatus) {
        this.requeststatus = requeststatus;
    }

    public String getMessage() {
        return this.message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }


	public String getCaseId() {
		return caseId;
	}


	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}


}