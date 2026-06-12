package workbench.apps.css.entities.generated;
// default package



/**
 * AttachmentType entity. @author MyEclipse Persistence Tools
 */

public class AttachmentType  implements java.io.Serializable {


    // Fields    

     private String typId;
     private String typName;
     private String isvalid;
     private String typDesc;


    // Constructors

    /** default constructor */
    public AttachmentType() {
    }

	/** minimal constructor */
    public AttachmentType(String typId, String typName, String isvalid) {
        this.typId = typId;
        this.typName = typName;
        this.isvalid = isvalid;
    }
    
    /** full constructor */
    public AttachmentType(String typId, String typName, String isvalid, String typDesc) {
        this.typId = typId;
        this.typName = typName;
        this.isvalid = isvalid;
        this.typDesc = typDesc;
    }

   
    // Property accessors

    public String getTypId() {
        return this.typId;
    }
    
    public void setTypId(String typId) {
        this.typId = typId;
    }

    public String getTypName() {
        return this.typName;
    }
    
    public void setTypName(String typName) {
        this.typName = typName;
    }

    public String getIsvalid() {
        return this.isvalid;
    }
    
    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }

    public String getTypDesc() {
        return this.typDesc;
    }
    
    public void setTypDesc(String typDesc) {
        this.typDesc = typDesc;
    }
   








}