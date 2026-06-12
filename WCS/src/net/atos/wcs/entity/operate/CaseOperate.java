package net.atos.wcs.entity.operate;

import java.util.HashSet;
import java.util.Set;

/**
 * CtCaseOperate entity. @author MyEclipse Persistence Tools
 */

public class CaseOperate implements java.io.Serializable {

	// Fields

	private String operateCode;
	private String operateName;
	private String operateNameEn;
	private String operateScript;
	private String buttonIcon;
	private String displayFlag; // œ‘ æ±Í ∂

	private int operateOrder;
	// Constructors

	/** default constructor */
	public CaseOperate() {
	}

	// Property accessors

	public String getOperateCode() {
		return this.operateCode;
	}

	public void setOperateCode(String operateCode) {
		this.operateCode = operateCode;
	}

	public String getOperateName() {
		return this.operateName;
	}

	public void setOperateName(String operateName) {
		this.operateName = operateName;
	}

	public String getOperateNameEn() {
		return this.operateNameEn;
	}

	public void setOperateNameEn(String operateNameEn) {
		this.operateNameEn = operateNameEn;
	}

	public String getOperateScript() {
		return this.operateScript;
	}

	public void setOperateScript(String operateScript) {
		this.operateScript = operateScript;
	}

	public String getButtonIcon() {
		return buttonIcon;
	}

	public void setButtonIcon(String buttonIcon) {
		this.buttonIcon = buttonIcon;
	}
	public String getDisplayFlag() {
		return displayFlag;
	}

	public void setDisplayFlag(String displayFlag) {
		this.displayFlag = displayFlag;
	}
	public boolean equals(Object other) {
        if ( (this == other ) ) return true;
		 if ( (other == null ) ) return false;
		 if ( !(other instanceof CaseOperate) ) return false;
		 CaseOperate castOther = ( CaseOperate ) other; 
        
		 return ( (this.getOperateCode()==castOther.getOperateCode()) || ( this.getOperateCode()!=null && castOther.getOperateCode()!=null && this.getOperateCode().equals(castOther.getOperateCode()) ));
  }
  
  public int hashCode() {
        int result = 17;
        
        result = 37 * result + ( getOperateCode() == null ? 0 : this.getOperateCode().hashCode() );
        return result;
  }

public int getOperateOrder() {
	return operateOrder;
}

public void setOperateOrder(int operateOrder) {
	this.operateOrder = operateOrder;
}   

}