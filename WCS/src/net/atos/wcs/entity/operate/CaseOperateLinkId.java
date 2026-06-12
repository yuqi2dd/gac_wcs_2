package net.atos.wcs.entity.operate;



/**
 * CtCaseTypeOperateId entity. @author MyEclipse Persistence Tools
 */

public class CaseOperateLinkId  implements java.io.Serializable {


    // Fields    

     private String caseTypeId;
     private String operateCode;


    // Constructors

    /** default constructor */
    public CaseOperateLinkId() {
    }

    
    /** full constructor */
    public CaseOperateLinkId(String caseTypeId, String operateCode) {
        this.caseTypeId = caseTypeId;
        this.operateCode = operateCode;
    }

   
    // Property accessors

    public String getCaseTypeId() {
        return this.caseTypeId;
    }
    
    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public String getOperateCode() {
        return this.operateCode;
    }
    
    public void setOperateCode(String operateCode) {
        this.operateCode = operateCode;
    }
   



   public boolean equals(Object other) {
         if ( (this == other ) ) return true;
		 if ( (other == null ) ) return false;
		 if ( !(other instanceof CaseOperateLinkId) ) return false;
		 CaseOperateLinkId castOther = ( CaseOperateLinkId ) other; 
         
		 return ( (this.getCaseTypeId()==castOther.getCaseTypeId()) || ( this.getCaseTypeId()!=null && castOther.getCaseTypeId()!=null && this.getCaseTypeId().equals(castOther.getCaseTypeId()) ) )
 && ( (this.getOperateCode()==castOther.getOperateCode()) || ( this.getOperateCode()!=null && castOther.getOperateCode()!=null && this.getOperateCode().equals(castOther.getOperateCode()) ) );
   }
   
   public int hashCode() {
         int result = 17;
         
         result = 37 * result + ( getCaseTypeId() == null ? 0 : this.getCaseTypeId().hashCode() );
         result = 37 * result + ( getOperateCode() == null ? 0 : this.getOperateCode().hashCode() );
         return result;
   }   





}