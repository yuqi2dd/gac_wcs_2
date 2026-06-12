package workbench.apps.css.entities.generated;

import java.util.Date;

import workbench.utils.DateUtils;

// default package



/**
 * Attachment entity. @author MyEclipse Persistence Tools
 */

public class Attachment  implements java.io.Serializable {


    // Fields    

     private String atmtId;
     private String atmtType;
     private String uploadUserId;
     private Date uploadTime;
     private String uploadPosition;
     private String fileLocation;
     private String fileName;
     private String caseId;
     private String realName;
     private String contractNo; // ºÏÍ¬ºÅ
    private String fileType;


    // Constructors

    public String getRealName() {
		return realName;
	}


	public void setRealName(String realName) {
		this.realName = realName;
	}


	/** default constructor */
    public Attachment() {
    }

    
    /** full constructor */
    public Attachment(String atmtId, String atmtType, String uploadUserId, Date uploadTime, String uploadPosition, String fileLocation, String fileName, String caseId,String realName,String contractNo) {
        this.atmtId = atmtId;
        this.atmtType = atmtType;
        this.uploadUserId = uploadUserId;
        this.uploadTime = uploadTime;
        this.uploadPosition = uploadPosition;
        this.fileLocation = fileLocation;
        this.fileName = fileName;
        this.caseId = caseId;
        this.realName = realName;
        this.contractNo = contractNo;
    }

   
    // Property accessors

    public String getAtmtId() {
        return this.atmtId;
    }
    
    public void setAtmtId(String atmtId) {
        this.atmtId = atmtId;
    }

    public String getAtmtType() {
        return this.atmtType;
    }
    
    public void setAtmtType(String atmtType) {
        this.atmtType = atmtType;
    }

    public String getUploadUserId() {
        return this.uploadUserId;
    }
    
    public void setUploadUserId(String uploadUserId) {
        this.uploadUserId = uploadUserId;
    }

    public Date getUploadTime() {
        return this.uploadTime;
    }
    
    public void setUploadTime(Date uploadTime) {
        this.uploadTime = uploadTime;
    }

    public String getUploadPosition() {
        return this.uploadPosition;
    }
    
    public void setUploadPosition(String uploadPosition) {
        this.uploadPosition = uploadPosition;
    }

    public String getFileLocation() {
        return this.fileLocation;
    }
    
    public void setFileLocation(String fileLocation) {
        this.fileLocation = fileLocation;
    }

    public String getCaseId() {
        return this.caseId;
    }
    
    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }


	public String getFileName() {
		return fileName;
	}


	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
   
	public String getUploadTimeStr() {
		String uploadTimeStr = 
			DateUtils.format(this.getUploadTime(), "yyyy-MM-dd HH:mm:ss");
		
		return uploadTimeStr;
	}

	public String getContractNo() {
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
}