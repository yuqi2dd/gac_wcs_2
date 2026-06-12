package workbench.functions.reui;

import java.util.Map;

import workbench.functions.reui.bean.ConditionDef;
import workbench.functions.reui.bean.ConditionInput;


public abstract class BaseOperator implements REUIConstant{


	public static final String OP_PARAM = "OP_PARAM";
	
	private String note;
	private boolean noParams = false;
	
	
	public boolean isNoParams() {
		return noParams;
	}

	public void setNoParams(boolean noParams) {
		this.noParams = noParams;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getOperatorKey(){
		String name = getClass().getName();
		return name.substring(name.lastIndexOf(".") + 1, name.length());
	}
//
//	public HashMap getParamMap(ConditionDef conditionDef, Map attrMap){
//		HashMap map = parseParamMap(conditionDef, attrMap);
//		for (Iterator iter = map.keySet().iterator(); iter.hasNext();) {
//			String key = (String) iter.next();
//			if(map.get(key) instanceof String[]) map.put(key, ((String[]) map.get(key))[0]);
//		}
//		return map;
//	}
	
	protected String[] warp(String cls, ConditionDef conditionDef, String condition){
		String attr = conditionDef.getAttribute().getAttr();
		String attr1 = attr.substring(0, attr.indexOf('.'));
		String attr2 = attr.substring(attr.indexOf('.') + 1, attr.length());
		String str = attr1 + ":" + cls + "( " + attr2 + " " + condition + " )";
		return new String[]{str};
	}
	
	protected String warp2Str(String cls, ConditionDef conditionDef, String condition){
		String attr = conditionDef.getAttribute().getAttr();
		String attr1 = attr.substring(0, attr.indexOf('.'));
		String attr2 = attr.substring(attr.indexOf('.') + 1, attr.length());
		String str = attr1 + ":" + cls + "( " + attr2 + " " + condition + " )";
		return str;
	}
	
	public abstract String getViewStr(String value);

	public abstract String[] getDrlStr(String cls, ConditionDef conditionDef, String value);
	
	public String parseValue(ConditionDef conditionDef, Map map) {
		String key = ConditionInput.getParamInputName(conditionDef, OP_PARAM);
		return ((String[]) map.get(key))[0];
	}
}
