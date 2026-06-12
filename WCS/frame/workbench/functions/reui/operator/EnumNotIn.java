package workbench.functions.reui.operator;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.bean.ConditionDef;

public class EnumNotIn extends BaseOperator {

	public EnumNotIn(){
		setNote("In");
	}

	public String getViewStr(String param) {
		if(param == null) return "";
		else return getNote() + " " + param;
	}

	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		// TODO Auto-generated method stub
		return null;
	}
}
