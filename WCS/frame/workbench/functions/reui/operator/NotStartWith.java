package workbench.functions.reui.operator;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.bean.ConditionDef;

public class NotStartWith extends BaseOperator {

	public NotStartWith() {
		setNote("Not start with");
	}

	public String getViewStr(String param) {
		if (param == null)
			return "";
		else
			return getNote() + " '" + param + "'";
	}

	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		if (param == null)
			return new String[]{};
		else {
			char[] paramArray = param.toCharArray();
			int length = paramArray.length;

			String matchS = "matches" + " " + "\"" + "(" + ".{0}$|";

			for (int i = 0; i < length; i++) {
				matchS = matchS + ".{" + i + "}" + "[" + "^" + paramArray[i]
						+ "]" + ".*" + "|";
				matchS = matchS + ".{" + i + "}" + "[" + paramArray[i] + "]"
						+ "$" + "|";
			}

			matchS = matchS.substring(0, matchS.lastIndexOf('|'));
			matchS = matchS.substring(0, matchS.lastIndexOf('|')) + ")" + "\"";

			return warp(cls, conditionDef, matchS);
		}
	}

}
