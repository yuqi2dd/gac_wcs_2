package workbench.functions.reui.operator;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.bean.ConditionDef;

public class StringIn extends BaseOperator {

	public StringIn(){
		setNote("IN");
	}

	public String getViewStr(String param) {
		if(param == null) return "";
		else return getNote() + " '" + param + "'";
	}

	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		if(param == null) return new String[]{};
		String[] strs = param.split("\\,");
		String rs = "";
		
		for (int i = 0; i < strs.length; i++) {
			rs = rs + "^" + strs[i] + "$|";
		}
		
		return warp(cls, conditionDef, "matches" + " " + "\"" + rs.substring(0, rs.length() - 1) + "\"");
		
	}
	
}
