package workbench.functions.reui.operator;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.bean.ConditionDef;

public class True extends BaseOperator {

	public True(){
		setNote("True");
	}

	public String getViewStr(String val) {
		return getNote();
	}

	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		return warp(cls, conditionDef, "==" + " true");
	}
}
