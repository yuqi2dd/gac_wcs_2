package workbench.functions.reui.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.EnumMeta;
import workbench.exceptions.global.exceptions.CommonException;
import workbench.functions.reui.BaseFormElement;
import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.ISortAble;
import workbench.functions.reui.input.InputBox;
import workbench.functions.reui.input.OptionItem;
import workbench.functions.reui.input.SelectBox;

public class ConditionInput implements ISortAble,Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 8391626692058012690L;

	public static final String PREFIX = "COND_OP_";
	
	private ConditionDef conditionDef;
	private SelectBox selectBox;
	private BaseFormElement inputBox;
	
	public ConditionInput(ConditionDef def, Map attrMap) throws InstantiationException, IllegalAccessException {
		super();
		conditionDef = def;
		initFormElement(attrMap);
	}

	public ConditionInput(ConditionCell cell) throws InstantiationException, IllegalAccessException, ClassNotFoundException {
		super();
		conditionDef = cell.getConditionDef();
		HashMap map = new HashMap();
		map.put(getParamInputName(getConditionDef(), BaseOperator.OP_PARAM), cell.getValue());
		map.put(getSelectBoxName(), cell.getOperator().getOperatorKey());
		initFormElement(map);
	}
	
	public void initFormElement(Map attrMap) throws InstantiationException, IllegalAccessException{
		String opKey = getValue(attrMap, getSelectBoxName());
		selectBox = new SelectBox();
		selectBox.setName(getSelectBoxName());
		List optionList = new ArrayList();
		BaseOperator checkedOperator = null;
		for (Iterator iter = getConditionDef().getAttribute().getParamType().getOperatorList().iterator(); iter.hasNext();) {
			BaseOperator operator = (BaseOperator) iter.next();
			if(opKey == null) opKey = operator.getOperatorKey();
			boolean checked = operator.getOperatorKey().equals(opKey);
			OptionItem item = new OptionItem(checked, false, operator.getOperatorKey(), operator.getNote());
			optionList.add(item);
			if(checked) checkedOperator = operator;
		}
		selectBox.setOptionList(optionList);
		if(checkedOperator == null) throw new IllegalArgumentException("opKey error! :" + opKey);
		
		
		
			if(getConditionDef().getAttribute().getEnumKey() == null || getConditionDef().getAttribute().getEnumKey().trim().length() == 0){
				inputBox = new InputBox();
				inputBox.setName(getParamInputName(getConditionDef(), BaseOperator.OP_PARAM));
				inputBox.setValue(getValue(attrMap, getParamInputName(getConditionDef(), BaseOperator.OP_PARAM)));
				inputBox.setDataType(getConditionDef().getAttribute().getDataType());
			} else {
				inputBox = new SelectBox();
				inputBox.setName(getParamInputName(getConditionDef(), BaseOperator.OP_PARAM));
				inputBox.setValue(getValue(attrMap, getParamInputName(getConditionDef(), BaseOperator.OP_PARAM)));
				inputBox.setOptionList(new ArrayList());
				inputBox.setDataType(getConditionDef().getAttribute().getDataType());
				OptionItem item = null;
				Map map = null;
				String id = null;
				String value = null;
				boolean checked = false;
				EnumMeta enumMeta = EnumLoader.getInstance().loadByName(getConditionDef().getAttribute().getEnumKey());
				for (Iterator iterator = enumMeta.getData().iterator(); iterator.hasNext();) {
					map = (Map) iterator.next();
					id = (String) map.get("id");
					value = (String) map.get("value");
					if(id.equals(inputBox.getValue())){
						 item = new OptionItem(true, false, id, id + "(" + value + ")");
						 checked = true;
					} else {
						 item = new OptionItem(false, false, id, id + "(" + value + ")");
					}
					inputBox.getOptionList().add(item);
				}
				if(checked) return;
				if(inputBox.getValue() != null && inputBox.getValue().trim().length() >= 0 && !checkedOperator.isNoParams()){
					inputBox.getOptionList().add(new OptionItem(true, true, inputBox.getValue(), inputBox.getValue()));
					inputBox.setInvalidVal(true);
				}
			}
	}
	

	public ConditionDef getConditionDef() {
		return conditionDef;
	}
	public void setConditionDef(ConditionDef conditionDef) {
		this.conditionDef = conditionDef;
	}
	public BaseFormElement getInputBox(){
		return this.inputBox;
	}
	public void setInputBox(BaseFormElement inputBox){
		this.inputBox = inputBox;
	}
	public SelectBox getSelectBox() {
		return selectBox;
	}
	public void setSelectBox(SelectBox selectBox) {
		this.selectBox = selectBox;
	}
	public String getSelectBoxName(){
		return getOperatorSelectBoxName(getConditionDef());
	}
	public String getFormElementName(BaseFormElement element){
		return getParamInputName(getConditionDef(), element.getKey());
	}
	private String getValue(Map attrMap, String key){
		return (String) attrMap.get(key);
	}
	public static String getOperatorSelectBoxName(ConditionDef conditionDef){
		return PREFIX + conditionDef.getKey();
	}
	public static String getParamInputName(ConditionDef conditionDef, String key){
		return PREFIX + conditionDef.getKey() + "_" + key;
	}

	public String getKey() {
		throw new CommonException("not implement this method!");
	}

	public String getSeq() {
		return getConditionDef().getSeq();
	}

	public void setSeq(String key) {
		throw new CommonException("not implement this method!");
	}
	
}
