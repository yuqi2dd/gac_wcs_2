package workbench.functions.reui.operator;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.bean.ConditionDef;

public class NumberEqual extends BaseOperator implements java.io.Serializable{


	/**
	 * 
	 */
	private static final long serialVersionUID = 3356600628383485596L;

	public NumberEqual(){
		setNote("=");
	}

	public String getViewStr(String param) {
		if(param == null) return "";
		else return getNote() + " " + param;
	}

	/* (non-Javadoc)
	 * @see workbench.functions.reui.BaseOperator#getDrlStr(java.util.Map)
	 */
	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		if(param == null) return new String[]{};
		else return warp(cls, conditionDef, "==" + " " + param);
	}
}
