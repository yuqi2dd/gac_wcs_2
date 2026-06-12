package workbench.functions.reui.operator;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.bean.ConditionDef;

public class NotEndWith extends BaseOperator {


	public NotEndWith(){
		setNote("Not end with");
	}

	public String getViewStr(String param) {
		if(param == null) return "";
		else return getNote() + " '" + param + "'";
	}

	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		if(param == null)
			return new String[]{};
		else 
		{
			char[] paramArray = param.toCharArray();
			int length = paramArray.length;
			
			String step = "";			
			for(int i=0; i<length; i++){
				step = step + "|" + "^" + "[" + paramArray[i] + "]" + ".{" + (length-i-1) + "}";
				step = step + "|" + ".*" + "[" + "^" + paramArray[i] + "]" + ".{" + (length-i-1) + "}";
			}			
			step = step.substring(step.indexOf('|')+1,step.length());
			step = step.substring(step.indexOf('|')+1,step.length());
			
			String matchS = "matches" + " " + "\"" + "(" + step + ")" + "\"";
			
			return warp(cls, conditionDef, matchS);
		}
	}
}
