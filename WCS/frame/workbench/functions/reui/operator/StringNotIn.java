package workbench.functions.reui.operator;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.bean.ConditionDef;

public class StringNotIn extends BaseOperator {

	public StringNotIn(){
		setNote("NOT IN");
	}

	public String getViewStr(String param) {
		if(param == null) return "";
		else return getNote() + " '" + param + "'";
	}


	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		if(param == null) return new String[]{};
		String[] strs = param.split("\\,");
		String[] rs = new String[strs.length];
		for (int i = 0; i < strs.length; i++) {
			rs[i] = warp2Str(cls, conditionDef, "!= " + "\"" + strs[i] + "\"");
		}
		return rs;
	}
}
