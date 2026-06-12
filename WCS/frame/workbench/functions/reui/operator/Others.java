package workbench.functions.reui.operator;

import java.util.Map;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.bean.ConditionDef;

public class Others extends BaseOperator implements java.io.Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 5467260843262835090L;

	public Others(){
		setNote("None");
		setNoParams(true);
	}

	public String getViewStr(String param) {
		return "";
	}

	public String[] getDrlStr(String cls, ConditionDef conditionDef, String param) {
		return new String[]{};
	}
	
	public String parseValue(ConditionDef conditionDef, Map map) {
		return "";
	}
}
