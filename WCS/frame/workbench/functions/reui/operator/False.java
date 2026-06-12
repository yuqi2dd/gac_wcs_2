package workbench.functions.reui.operator;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.bean.ConditionDef;

public class False extends BaseOperator {

	public False(){
		setNote("False");
	}

	public String getViewStr(String param) {
		return getNote();
	}

	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		return warp(cls, conditionDef, "==" + " false");
	}
}
