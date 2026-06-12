package workbench.functions.reui.operator;

import java.io.Serializable;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.ISortAble;
import workbench.functions.reui.bean.ConditionDef;

public class LessThanOrEqual extends BaseOperator  implements Serializable {


	/**
	 * 
	 */
	private static final long serialVersionUID = -58141910800671619L;

	public LessThanOrEqual(){
		setNote("&lt;=");
	}

	public String getViewStr(String param) {
		if(param == null) return "";
		else return getNote() + " " + param;
	}

	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		if(param == null) return new String[]{};
		else return warp(cls, conditionDef, "<=" + " " + param);
	}
}
