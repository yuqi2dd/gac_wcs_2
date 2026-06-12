package workbench.functions.reui.operator;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.bean.ConditionDef;

public class Contain extends BaseOperator {


	public Contain(){
		setNote("Contain");
	}

	public String getViewStr(String param) {
		if(param == null) return "";
		else return getNote() + " '" + param + "'";
	}

	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		if(param == null) return new String[]{};
		else return warp(cls, conditionDef, "matches" + " " + "\"" + "(.*" + param + ".*)" + "\"");
	}
}
