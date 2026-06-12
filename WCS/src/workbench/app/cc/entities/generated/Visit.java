package workbench.app.cc.entities.generated;
// default package

import java.util.Date;

import workbench.entities.generated.User;


/**
 * Visit entity. @author MyEclipse Persistence Tools
 */

public class Visit  implements java.io.Serializable {


    // Fields    

     private Long id;
     private String caseId;
     private Date vpdte;
     private String stage;
     private Date vdte;
     private String vuserid;
     private String vaddrtyp;
     private String vcusttyp;
     private String vresult;
     private String photoflag;
     private String recordflag;
     private String vcontent;
     private String description;
     private Date createddte;
     private Date lastmodifieddte;

     private User vuser;
     
    // Constructors

    /** default constructor */
    public Visit() {
    }

	/** minimal constructor */
    public Visit(Date createddte, Date lastmodifieddte) {
        this.createddte = createddte;
        this.lastmodifieddte = lastmodifieddte;
    }
    
    /** full constructor */
    public Visit(Date vpdte, String stage, Date vdte, String vuserid, String vaddrtyp, String vcusttyp, String vresult, String photoflag, String recordflag, String vcontent, String description, Date createddte, Date lastmodifieddte) {
        this.vpdte = vpdte;
        this.stage = stage;
        this.vdte = vdte;
        this.vuserid = vuserid;
        this.vaddrtyp = vaddrtyp;
        this.vcusttyp = vcusttyp;
        this.vresult = vresult;
        this.photoflag = photoflag;
        this.recordflag = recordflag;
        this.vcontent = vcontent;
        this.description = description;
        this.createddte = createddte;
        this.lastmodifieddte = lastmodifieddte;
    }

   
    // Property accessors

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Date getVpdte() {
        return this.vpdte;
    }
    
    public void setVpdte(Date vpdte) {
        this.vpdte = vpdte;
    }

    public String getStage() {
        return this.stage;
    }
    
    public void setStage(String stage) {
        this.stage = stage;
    }

    public Date getVdte() {
        return this.vdte;
    }
    
    public void setVdte(Date vdte) {
        this.vdte = vdte;
    }

    public String getVuserid() {
        return this.vuserid;
    }
    
    public void setVuserid(String vuserid) {
        this.vuserid = vuserid;
    }

    public String getVaddrtyp() {
        return this.vaddrtyp;
    }
    
    public void setVaddrtyp(String vaddrtyp) {
        this.vaddrtyp = vaddrtyp;
    }

    public String getVcusttyp() {
        return this.vcusttyp;
    }
    
    public void setVcusttyp(String vcusttyp) {
        this.vcusttyp = vcusttyp;
    }

    public String getVresult() {
        return this.vresult;
    }
    
    public void setVresult(String vresult) {
        this.vresult = vresult;
    }

    public String getPhotoflag() {
        return this.photoflag;
    }
    
    public void setPhotoflag(String photoflag) {
        this.photoflag = photoflag;
    }

    public String getRecordflag() {
        return this.recordflag;
    }
    
    public void setRecordflag(String recordflag) {
        this.recordflag = recordflag;
    }

    public String getVcontent() {
        return this.vcontent;
    }
    
    public void setVcontent(String vcontent) {
        this.vcontent = vcontent;
    }

    public String getDescription() {
        return this.description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }

    public Date getCreateddte() {
        return this.createddte;
    }
    
    public void setCreateddte(Date createddte) {
        this.createddte = createddte;
    }

    public Date getLastmodifieddte() {
        return this.lastmodifieddte;
    }
    
    public void setLastmodifieddte(Date lastmodifieddte) {
        this.lastmodifieddte = lastmodifieddte;
    }

	public String getCaseId() {
		return caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public User getVuser() {
		return vuser;
	}

	public void setVuser(User vuser) {
		this.vuser = vuser;
	}
   








}