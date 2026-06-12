package workbench.functions.reui.bean;

import java.io.Serializable;
import java.util.Iterator;
import java.util.Map;

import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.EnumMeta;

public class ConditionViewCell implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -1420008948119783661L;
	private boolean invalidVal = false;
	private String enumKey;
	private String value;
	private String title;
	private String unit;
	private String fieldName;
	
	public ConditionViewCell(String rowKey, ConditionCell cell){
		setEnumKey(cell.getConditionDef().getAttribute().getEnumKey());
		setUnit(cell.getConditionDef().getAttribute().getUnit());
		setValue(cell.getValue());
		setFieldName(cell.getConditionDef().getKey() + "_" + rowKey);
		
		if(getEnumKey() != null && getEnumKey().trim().length() > 0){
			EnumMeta enumMeta = EnumLoader.getInstance().loadByName(getEnumKey());
			if(!cell.getOperator().isNoParams())
				setInvalidVal(true);
			Map map = null;
			for (Iterator iter = enumMeta.getData().iterator(); iter.hasNext();) {
				map = (Map) iter.next();
				if(map.get("id").equals(getValue())){
					setInvalidVal(false);
					setTitle((String) map.get("value"));
					break;
				}
			}
			if(isInvalidVal()) setTitle("Invalid Value!");
		} else {
			setInvalidVal(false);
		}
		setValue(cell.getOperator().getViewStr(getValue()));
	}

	
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public String getEnumKey() {
		return enumKey;
	}
	public void setEnumKey(String enumKey) {
		this.enumKey = enumKey;
	}
	public String getFieldName() {
		return fieldName;
	}

	public void setFieldName(String fieldName) {
		this.fieldName = fieldName;
	}

	public boolean isInvalidVal() {
		return invalidVal;
	}

	public void setInvalidVal(boolean invalidVal) {
		this.invalidVal = invalidVal;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}
	
	
}
