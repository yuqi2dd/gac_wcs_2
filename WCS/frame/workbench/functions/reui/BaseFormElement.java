package workbench.functions.reui;

import java.io.Serializable;
import java.util.List;


public abstract class BaseFormElement implements REUIConstant, Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -8847879507819551651L;
	private String label;
	private String key;
	private String name;
	private String value;
	private String checked;
	private String dataType;
	private boolean invalidVal = false;
	private List optionList;


	public boolean isInvalidVal() {
		return invalidVal;
	}
	public void setInvalidVal(boolean invalidVal) {
		this.invalidVal = invalidVal;
	}
	public String getChecked() {
		return checked;
	}
	public void setChecked(String checked) {
		this.checked = checked;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public List getOptionList() {
		return optionList;
	}

	public void setOptionList(List optionList) {
		this.optionList = optionList;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}
	
	public String getDataType() {
		return dataType;
	}
	public void setDataType(String dataType) {
		if (dataType != null)
			dataType = dataType.trim();
		this.dataType = dataType;
	}
	
	public abstract String getHtmlForm();
}
