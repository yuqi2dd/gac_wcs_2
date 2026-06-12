package workbench.functions.reui.operator;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.IStatusModifiable;
import workbench.functions.reui.bean.ConditionDef;

public class StringEqual extends BaseOperator  implements java.io.Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -1658208025179660777L;

	public StringEqual(){
		setNote("=");
	}

	public String getViewStr(String param) {
		if(param == null) return "";
		else return getNote() + " '" + param + "'";
	}

	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		if(param == null) return new String[]{};
		else return warp(cls, conditionDef, "==" + " " + "\"" + param + "\"");
	}

	
}
