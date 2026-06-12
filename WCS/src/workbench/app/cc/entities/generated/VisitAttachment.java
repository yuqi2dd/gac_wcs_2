package workbench.app.cc.entities.generated;
// default package

import java.util.Date;


/**
 * VisitAttachment entity. @author MyEclipse Persistence Tools
 */

public class VisitAttachment  implements java.io.Serializable {


    // Fields    

     private Long id;
     private String typ;
     private String fileName;
     private Date uploadTime;
     private String url;
     private Long visitId;


    // Constructors

    /** default constructor */
    public VisitAttachment() {
    }

	/** minimal constructor */
    public VisitAttachment(String typ, String fileName, Date uploadTime) {
        this.typ = typ;
        this.fileName = fileName;
        this.uploadTime = uploadTime;
    }
    
    /** full constructor */
    public VisitAttachment(String typ, String fileName, Date uploadTime, String url, Long visitId) {
        this.typ = typ;
        this.fileName = fileName;
        this.uploadTime = uploadTime;
        this.url = url;
        this.visitId = visitId;
    }

   
    // Property accessors

    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getTyp() {
        return this.typ;
    }
    
    public void setTyp(String typ) {
        this.typ = typ;
    }

    public String getFileName() {
        return this.fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Date getUploadTime() {
        return this.uploadTime;
    }
    
    public void setUploadTime(Date uploadTime) {
        this.uploadTime = uploadTime;
    }

    public String getUrl() {
        return this.url;
    }
    
    public void setUrl(String url) {
        this.url = url;
    }

    public Long getVisitId() {
        return this.visitId;
    }
    
    public void setVisitId(Long visitId) {
        this.visitId = visitId;
    }


}