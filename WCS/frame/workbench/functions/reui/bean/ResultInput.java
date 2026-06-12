package workbench.functions.reui.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.EnumMeta;
import workbench.exceptions.global.exceptions.CommonException;
import workbench.functions.reui.BaseFormElement;
import workbench.functions.reui.ISortAble;
import workbench.functions.reui.input.InputBox;
import workbench.functions.reui.input.OptionItem;
import workbench.functions.reui.input.SelectBox;

public class ResultInput implements ISortAble,Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -435913842028596627L;

	public static final String PREFIX = "RES_";
	
	private ResultDef resultDef;
	private BaseFormElement inputBox;
	
	public ResultInput(ResultDef def, Map attrMap) throws InstantiationException, IllegalAccessException {
		super();
		resultDef = def;
		initFormElement(attrMap);
	}

	public ResultInput(ResultCell cell) throws InstantiationException, IllegalAccessException {
		super();
		resultDef = cell.getResultDef();
		HashMap map = new HashMap();
		map.put(getFormElementName(), cell.getValue());
		initFormElement(map);
	}
	
	private void initFormElement(Map attrMap) throws InstantiationException, IllegalAccessException{
		
		if(resultDef.getEnumKey() == null || resultDef.getEnumKey().trim().length() == 0){
			inputBox = new InputBox();
			inputBox.setName(getFormElementName());
			inputBox.setValue(getValue(attrMap, getFormElementName()));
		} else {
			inputBox = new SelectBox();
			inputBox.setName(getFormElementName());
			inputBox.setValue(getValue(attrMap, getFormElementName()));
			inputBox.setOptionList(new ArrayList());
			OptionItem item = null;
			Map map = null;
			String id = null;
			String value = null;
			boolean checked = false;
			EnumMeta enumMeta = EnumLoader.getInstance().loadByName(resultDef.getEnumKey());
			for (Iterator iter = enumMeta.getData().iterator(); iter.hasNext();) {
				map = (Map) iter.next();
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
			if(inputBox.getValue() != null && inputBox.getValue().trim().length() > 0){
				inputBox.getOptionList().add(new OptionItem(true, true, inputBox.getValue(), inputBox.getValue()));
				inputBox.setInvalidVal(true);
			}
		}
	}
	
	public ResultDef getResultDef() {
		return resultDef;
	}

	public void setResultDef(ResultDef resultDef) {
		this.resultDef = resultDef;
	}

	public String getFormElementName(){
		return getResultInputName(getResultDef());
	}

	public static String getResultInputName(ResultDef resultDef){
		return PREFIX + resultDef.getKey();
	}
	
	private String getValue(Map attrMap, String key){
		return (String) attrMap.get(key);
	}
	public BaseFormElement getInputBox() {
		return inputBox;
	}
	public void setInputBox(BaseFormElement inputBox) {
		this.inputBox = inputBox;
	}

	public String getKey() {
		throw new CommonException("not implement this method!");
	}

	public String getSeq() {
		return getResultDef().getSeq();
	}

	public void setSeq(String key) {
		throw new CommonException("not implement this method!");
	}
	
}
